package com.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * JavaFXマルチスレッド規則違反サンプル
 * 「java.lang.IllegalStateException: Not on FX application thread」を意図的に発生させるコード
 */
public class Launcher extends Application {

    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        // UI コンポーネント
        Label titleLabel = new Label("JavaFX マルチスレッド規則違反の実演");
        titleLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        statusLabel = new Label("初期状態");
        statusLabel.setStyle("-fx-font-size: 14; -fx-padding: 20;");

        // エラーを発生させるボタン
        Button failButton = new Button("❌ エラーを発生させる\n（スレッド規則違反 - 直接UI更新）");
        failButton.setStyle("-fx-font-size: 12; -fx-padding: 10;");
        failButton.setOnAction(e -> onFailTaskButtonClick());

        // 正しい方法のボタン
        Button correctButton = new Button("✓ 正しい方法\n（Platform.runLater使用）");
        correctButton.setStyle("-fx-font-size: 12; -fx-padding: 10;");
        correctButton.setOnAction(e -> onCorrectTaskButtonClick());

        // レイアウト
        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 30;");
        layout.getChildren().addAll(titleLabel, statusLabel, failButton, correctButton);

        Scene scene = new Scene(layout, 500, 400);
        primaryStage.setTitle("JavaFX マルチスレッド規則違反デモ");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * 【NG】バックグラウンドスレッドから直接UI部品を操作 → IllegalStateException が発生
     */
    private void onFailTaskButtonClick() {
        statusLabel.setText("処理中... (バックグラウンドで3秒待機)");

        // 新しいスレッド（バックグラウンドスレッド）を開始
        new Thread(() -> {
            try {
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                System.out.println("【エラーパターン】バックグラウンドスレッドから直接UI更新");
                System.out.println("現在のスレッド: " + Thread.currentThread().getName());
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

                // 3秒待機（重い処理のシミュレーション）
                Thread.sleep(3000);

                // 【致命的エラー】UIスレッド以外から直接UI部品を操作しようとする
                // JavaFX は厳格なスレッド安全性チェックを行うため、ここで例外が発生
                System.out.println("UI更新を試みています...");
                statusLabel.setText("❌ 【エラー】スレッドルール違反によるクラッシュ！");

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (IllegalStateException e) {
                System.err.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                System.err.println("【予想通りエラー発生】");
                System.err.println("例外クラス: " + e.getClass().getName());
                System.err.println("メッセージ: " + e.getMessage());
                System.err.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * 【OK】Platform.runLater()を使用してFXスレッドで実行
     */
    private void onCorrectTaskButtonClick() {
        statusLabel.setText("処理中... (バックグラウンドで3秒待機)");

        // 新しいスレッド（バックグラウンドスレッド）を開始
        new Thread(() -> {
            try {
                System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                System.out.println("【正解パターン】Platform.runLater()でFXスレッドに委譲");
                System.out.println("バックグラウンドスレッド: " + Thread.currentThread().getName());
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

                // 3秒待機（重い処理のシミュレーション）
                Thread.sleep(3000);

                // 【正解】Platform.runLater()を使用してUI更新をFXスレッドで実行
                Platform.runLater(() -> {
                    System.out.println("UI更新スレッド: " + Thread.currentThread().getName());
                    System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                    statusLabel.setText("✓ 正常に完了！（Platform.runLater()で安全に更新）");
                });

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}
