# 注文処理システム 詳細設計書

## 1. クラス設計定義

注文情報を `Order`、注文IDを `long` 型で表す。

### OrderService

ユーザーから注文を受け付け、決済と保存を順番に依頼する。

| 種別       | 名前                      | 型・戻り値        | 役割                                       |
| ---------- | ------------------------- | ----------------- | ------------------------------------------ |
| フィールド | `paymentService`          | `PaymentService`  | 決済を依頼する相手を保持する。             |
| フィールド | `orderRepository`         | `OrderRepository` | 注文の保存を依頼する相手を保持する。       |
| メソッド   | `placeOrder(Order order)` | `long`            | 決済に成功した注文を保存し、注文IDを返す。 |

### PaymentService

| 種別       | 名前                   | 型・戻り値 | 役割                                                         |
| ---------- | ---------------------- | ---------- | ------------------------------------------------------------ |
| フィールド | なし                   | ―          | この設計では定義しない。                                     |
| メソッド   | `process(Order order)` | `boolean`  | 注文の決済を行い、成功なら `true`、失敗なら `false` を返す。 |

### OrderRepository

| 種別       | 名前                     | 型・戻り値        | 役割                                                     |
| ---------- | ------------------------ | ----------------- | -------------------------------------------------------- |
| フィールド | なし                     | ―                 | この設計では定義しない。                                 |
| メソッド   | `save(Order order)`      | `long`            | 注文を保存し、発行された注文IDを返す。                   |
| メソッド   | `findById(long orderId)` | `Optional<Order>` | 注文IDで検索し、該当する注文がない場合は空の結果を返す。 |

### クラス図

```mermaid
classDiagram
    class OrderService {
        -PaymentService paymentService
        -OrderRepository orderRepository
        +placeOrder(Order order) long
    }
    class PaymentService {
        +process(Order order) boolean
    }
    class OrderRepository {
        +save(Order order) long
        +findById(long orderId) Optional~Order~
    }
    OrderService --> PaymentService : 決済を依頼
    OrderService --> OrderRepository : 保存を依頼
```

## 2. 注文処理のシーケンス

| 順番 | 呼び出し元      | 呼び出し先      | 処理内容                                                                            |
| ---- | --------------- | --------------- | ----------------------------------------------------------------------------------- |
| 1    | ユーザー        | OrderService    | `placeOrder(order)` で注文を依頼する。                                              |
| 2    | OrderService    | PaymentService  | `process(order)` で決済を依頼する。                                                 |
| 3    | PaymentService  | OrderService    | 決済結果を返す。失敗なら、OrderService はユーザーにエラーを通知して処理を終了する。 |
| 4    | OrderService    | OrderRepository | 決済成功時に `save(order)` で注文の保存を依頼する。                                 |
| 5    | OrderRepository | OrderService    | 保存した注文のIDを返す。                                                            |
| 6    | OrderService    | ユーザー        | 注文IDを返し、注文完了を知らせる。                                                  |

```mermaid
sequenceDiagram
    actor U as ユーザー
    participant S as OrderService
    participant P as PaymentService
    participant R as OrderRepository
    U->>S: placeOrder(order)
    S->>P: process(order)
    P-->>S: 決済結果
    alt 決済成功
        S->>R: save(order)
        R-->>S: 注文ID
        S-->>U: 注文完了（注文ID）
    else 決済失敗
        S-->>U: 決済エラー
    end
```
