package com.example;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class HelloController {
    @FXML
    private Label statusLabel;

    @FXML
    protected void onFailTaskButtonClick() {
        statusLabel.setText("バックグラウンド処理中... (3秒待機)");

        // 新しいスレッド（バックグラウンドスレッド）を開始
        new Thread(() -> {
            try {
                // 3秒待機（重い処理のシミュレーション）
                Thread.sleep(3000);

                // 【NG】UIスレッド以外から直接UI部品を操作しようとする
                // ここで IllegalStateException が発生してプログラムがクラッシュします
                System.out.println("現在のスレッド: " + Thread.currentThread().getName());
                statusLabel.setText("❌ スレッドルール違反！エラーが発生しました！");

            } catch (IllegalStateException e) {
                System.err.println("【予想通りエラー発生】" + e.getClass().getName());
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    protected void onCorrectTaskButtonClick() {
        statusLabel.setText("バックグラウンド処理中... (3秒待機)");

        // 新しいスレッド（バックグラウンドスレッド）を開始
        new Thread(() -> {
            try {
                // 3秒待機（重い処理のシミュレーション）
                Thread.sleep(3000);

                // 【OK】Platform.runLater()を使用してFXスレッドで実行
                Platform.runLater(() -> {
                    System.out.println("現在のスレッド: " + Thread.currentThread().getName());
                    statusLabel.setText("✓ 正常に完了！（Platform.runLaterを使用）");
                });

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}