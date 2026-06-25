# JavaFX マルチスレッド規則違反デモ

このプロジェクトは、JavaFXの厳格なマルチスレッド規則を**意図的に破り**、`IllegalStateException`を発生させるサンプルコードです。

## エラーが発生する仕組み

### JavaFXのスレッド安全性ルール

JavaFXではUI操作（レイアウト変更、イベント処理、テキスト更新など）は、**JavaFX Application Thread**という専用スレッドでのみ実行可能です。

```
┌──────────────────────────────────────────────────────────────┐
│                    JavaFX アプリケーション                       │
├──────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌─ JavaFX Application Thread ─┐    ┌─ バックグラウンド ─┐  │
│  │  （UI操作はここでのみ可能）    │    │  スレッド        │  │
│  │  - ボタンクリック            │    │                 │  │
│  │  - テキスト更新 ✓           │    │  NG! ✗         │  │
│  │  - ラベル描画 ✓             │    │  直接UI操作     │  │
│  └───────────────────────────┘    └─────────────────┘  │
│                                                               │
└──────────────────────────────────────────────────────────────┘
```

### エラーが発生するパターン（NG）

```java
new Thread(() -> {
    // バックグラウンドスレッド内で実行
    statusLabel.setText("Hello");  // ❌ 直接UI操作 → IllegalStateException!
}).start();
```

**エラーメッセージ：**
```
java.lang.IllegalStateException: Not on FX application thread
	at javafx.graphics@xx/javafx.scene.control.Label.setText(Label.java)
	at com.example.Launcher.lambda$onFailTaskButtonClick$0(Launcher.java:XX)
	at java.base/java.lang.Thread.run(Thread.java:840)
```

### エラーが発生する流れ

| ステップ | 実行内容 | スレッド |
|---------|--------|--------|
| 1 | ボタンクリック | FX Application Thread |
| 2 | `onFailTaskButtonClick()`メソッド呼び出し | FX Application Thread |
| 3 | 新しいスレッド起動 | FX Application Thread |
| 4 | バックグラウンド処理実行（3秒待機） | **バックグラウンドスレッド** |
| 5 | `statusLabel.setText()`呼び出し | **バックグラウンドスレッド** ← ルール違反！ |
| 6 | **IllegalStateException 発生！** | **バックグラウンドスレッド** |

JavaFXの内部では、スレッドIDを検証するコードがあります：

```java
// JavaFXの内部実装（簡略版）
public void setText(String text) {
    // 現在のスレッドが FX Application Thread か確認
    if (!Platform.isFxApplicationThread()) {
        throw new IllegalStateException("Not on FX application thread");
    }
    // UI操作を実行...
}
```

### 解決方法：`Platform.runLater()`の使用

バックグラウンドスレッドから安全にUI操作をするには、`Platform.runLater()`を使用します：

```java
new Thread(() -> {
    // バックグラウンドスレッド内
    Thread.sleep(3000);  // 重い処理
    
    // UI操作をFXスレッドに委譲
    Platform.runLater(() -> {
        statusLabel.setText("Complete!");  // ✓ FX Application Thread で実行
    });
}).start();
```

**実行フロー：**

```
バックグラウンドスレッド          FX Application Thread
    ↓                                   ↓
重い処理を実行 ──────┐            イベント処理
                  │
                  └──→ runLater()で予約
                        ↓
                     キューに追加 ──→ ラベル更新 ✓
```

## 実行方法

### IntelliJ IDEAで実行

1. プロジェクトをIDEで開く
2. `Launcher`クラスを右クリック → **「Run 'Launcher'」**を選択

### コマンドラインで実行

```bash
mvn clean javafx:run
```
（Mavenがインストールされている場合）

## 実行時の動作

| ボタン | 動作 |
|--------|------|
| **❌ エラーを発生させる** | 3秒待機後、コンソールに`IllegalStateException`が出力されてクラッシュ |
| **✓ 正しい方法** | 3秒待機後、ラベルが正常に更新される |

## 重要なポイント

✓ **JavaFXアーキテクチャの本質**
- UI操作は単一のスレッド（JavaFX Application Thread）に限定される
- マルチスレッド対応の別スレッドからUI操作はできない

✓ **スレッド安全性**
- JavaFXは厳格なスレッド安全性チェックを実行
- ルール違反は即座に例外として検出される

✓ **解決策**
- `Platform.runLater()`を使用してUI操作をFXスレッドに委譲
- バックグラウンドスレッドは重い処理のみを実行