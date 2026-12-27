# プライバシーポリシー — LaneDeck

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (マアニ・シン / Maani Singh)  
**登録住所:** 89 Queens Head Road, Birmingham, UK  
**連絡先メール:** maanindersinghsidhu@gmail.com  
**パッケージID:** `com.northfield.lanedeck`

## 1. ローカルファースト & オフラインアーキテクチャ
LaneDeckは、アカウントを必要とせず、プールサイドで完全にオフラインで動作するように設計されています。ワークアウトデッキ、クリティカルスイムスピード（CSS）テストのエントリ、SWOLFストロークのログ、および表示設定は、デバイス上の暗号化されたRoom SQLiteデータベースとJetpack DataStoreにローカルに保存されます。当社は、分析、行動テレメトリー、またはサードパーティの広告識別子を収集しません。

## 2. オプションのGoogleサインイン & クラウドスクワッド同期
Pro & 同期画面内でGoogle Credential Managerを介してサインインすることを選択した場合：
- 認証には、Google Identity Platformのテナント分離（`lane-deck-fw42h`）を使用します。
- サインインしたUIDとメールアドレスは、テナントロックされたセキュリティルールによって保護された、名前付きCloud Firestoreデータベース（`lane-deck`）内のプライベートドキュメントのスコープ設定にのみ使用されます。
- いつでもサインアウトできます。ローカルデッキはオフラインでも引き続きアクセス可能です。

## 3. オプションのコーチホワイトボードOCR (Firebase AI Logic)
Proユーザーがホワイトボードノートまたは添付された練習写真の**デッキにインポート**をタップすると、選択された画像とコーチの速報プロンプトがTLS経由でFirebase AI Logic（`gemini-2.5-flash`）に送信され、デッキ用の構造化されたワークアウトブロックを解析するために厳密に使用されます。画像が販売されたり、広告に使用されたり、バックグラウンドでスキャンされたりすることは決してありません。オフラインの場合や未設定の場合、LaneDeckはオンデバイスの決定論的パーサーにフォールバックします。

## 4. Google Play課金
サブスクリプション（`lanedeck_pro_monthly`、`lanedeck_pro_yearly`）および買い切り（`lanedeck_pro_lifetime`）は、Google Play Billing Library v8によって独占的に処理されます。Northfield Software LTDは、お客様の支払いカードの詳細を受け取ったり保存したりすることはありません。

## 5. エクスポートと権限
- `POST_NOTIFICATIONS`および`FOREGROUND_SERVICE_SPECIAL_USE`: アクティブなプールサイド出発タイマー通知を開始するときにのみ使用されます。
- CSV、JSON、およびラミネート加工キックボードPDFのエクスポートは、アプリスコープファイルに書き込まれるか、明示的なユーザー共有のために表示されます。エクスポートされたスプレッドシートはCSV数式プレフィックスを無効化します。

## 6. データ削除とサポート
クラウド同期されたデッキの削除依頼やプライバシーに関する質問については、`maanindersinghsidhu@gmail.com`までご連絡いただくか、Northfield Software LTD（89 Queens Head Road, Birmingham, UK）まで郵送でお問い合わせください。
