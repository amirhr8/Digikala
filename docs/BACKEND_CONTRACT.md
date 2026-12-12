# Backend contract

Client contract at baseline `f2bf493`, audited on 2026-12-11. It reflects Retrofit interfaces, Gson DTOs, `NetworkModule`, `Constants`, the paging sources and the checkout call sites under `app/src/main/java/ir/truelearn/digikala/`. The Postman comparison is based on the 19 requests in the checked-in collection. The backend and payment provider were not called during this audit.

## Transport and authentication

| Client | Base URL | Current behavior |
|---|---|---|
| Storefront | `https://truelearn-digikala.iran.liara.run/api/` | Shared OkHttp client adds `x-api-key` from `BuildConfig.X_API_KEY` and `lang` from the current language when the request URL starts with this base URL. |
| Payment | `https://api.zarinpal.com/pg/v4/payment/` | Named Retrofit instance shares OkHttp and Gson. Storefront headers are scoped to the storefront URL. |

- Both clients use HTTPS, default Gson conversion and 60-second OkHttp connect, read and write timeouts. POST bodies are JSON. Gson uses the DTO field names and default null omission. Preserve case, including `_id`, `__v`, gateway snake_case and cart enum names.
- Supply the existing payment merchant identifier through `ZARINPAL_MERCHANT_ID` in local configuration. The client sends it as `merchant_id` for both gateway operations.
- Language codes are `fa` and `en`, with Persian as the DataStore default. Preserve auth token placement per endpoint. There is no bearer-header interceptor or separate token refresh endpoint in this client.
- Initial login, registration UI and startup re-authentication use the same `POST v1/login`. Phone and password go in the JSON body over TLS. The client stores session text, including the password used to re-authenticate, in Preferences DataStore. Local encryption uses configured key and IV bytes with `AES/CBC/PKCS5Padding` and Android `Base64.DEFAULT`. This AES encoding is local storage behavior. The API key and local AES parameters are loaded through `BuildConfig`.
- Storefront responses use `ResponseResult<T>` with `message: String`, `data: T` and `success: Boolean`. `BaseApiResponse` currently maps successful HTTP with a decoded body into `NetworkResult.Success` without checking `success`. HTTP failures, absent bodies and exceptions go through the error path. Payment uses separate response structures.

## Storefront endpoints

Paths are relative to the storefront base. All query fields in these declarations are Kotlin `String`. Requests with no query or body are marked with an em dash.

| Area | Method and path | Query or JSON body | Envelope data |
|---|---|---|---|
| Home | GET `v1/getSlider` | — | `List<Slider>` |
| Home | GET `v1/get4Banners` | — | `List<Slider>` |
| Home | GET `v1/getCenterBanners` | — | `List<Slider>` |
| Home | GET `v1/getAmazingProducts` | — | `List<AmazingItem>` |
| Home | GET `v1/getSuperMarketAmazingProducts` | — | `List<AmazingItem>` |
| Home | GET `v1/getBestsellerProducts` | — | `List<StoreProduct>` |
| Home | GET `v1/getMostVisitedProducts` | — | `List<StoreProduct>` |
| Home | GET `v1/getMostFavoriteProducts` | — | `List<StoreProduct>` |
| Home | GET `v1/getMostDiscountedProducts` | — | `List<StoreProduct>` |
| Catalog | GET `v1/getCategories` | — | `List<MainCategory>` |
| Catalog | GET `v1/getSubCategories` | — | `SubCategory` |
| Catalog | GET `v1/getProductByCategory` | `categoryName, pageSize, pageNumber` | `List<StoreProduct>` |
| Catalog | GET `v1/getProductBySubCategory` | `subCategoryId, pageSize, pageNumber` | `List<StoreProduct>` |
| Catalog | GET `v1/getProductById` | `id` | `ProductDetail` |
| Catalog | GET `v1/getSimilarProducts` | `categoryId` | `List<StoreProduct>` |
| Basket | GET `v1/getAllProducts` | — | `List<StoreProduct>` |
| Profile | POST `v1/login` | `LoginRequest` | `LoginResponse` |
| Profile | POST `v1/setUserName` | `SetUserNameRequest` | `String` |
| Profile | GET `v1/getUserOrders` | `token` | `List<OrderFullDetail>` |
| Address | GET `v1/getUserAddress` | `token` | `List<UserAddress>` |
| Address | POST `v1/saveUserAddress` | `AddAddressRequest` | `String` |
| Checkout | GET `v1/getShippingCost` | `address` | `Int` |
| Checkout | POST `v1/setNewOrder` | `OrderDetail` | `String` used as the order ID |
| Checkout | POST `v1/confirmPurchase` | `ConfirmPurchase` | `String` |
| Comments | POST `v1/setNewComment` | `NewComment` | `String` |
| Comments | GET `v1/getAllProductComments` | `id, pageSize, pageNumber` | `List<Comment>` |
| Comments | GET `v1/getUserComments` | `token, pageSize, pageNumber` | `List<Comment>` |

Paging sources request page `"1"` first and send page size `"5"`. Active and saved carts and favorites are local Room features. The basket suggestions come from `getAllProducts`.

### Storefront JSON models

Fields below are strings unless a type or nullability is specified. Long and integer fields serialize as JSON numbers.

| DTO | Fields |
|---|---|
| `LoginRequest` | `phone, password` |
| `LoginResponse` | `phone, id, name, role, token` |
| `SetUserNameRequest` | `token, name` |
| `AddAddressRequest` | `token, address, postalCode, phone, name` |
| `UserAddress` | `address, createdAt, name, phone, postalCode, updatedAt, userId` |
| `NewComment` | `token, productId, star:Int, title, description, userName` |
| `Comment` | `_id, title, description, star:Int, productId, userId, userName, updatedAt, createdAt, __v:Int` |
| `OrderDetail` | `token, orderAddress, orderTotalDiscount:Long, orderTotalPrice:Long, orderUserName, orderUserPhone, orderProducts:List<CartItem>` |
| `OrderFullDetail` | `token, _id, userId, orderAddress, orderTotalDiscount:Long, orderTotalPrice:Long, orderUserName, orderUserPhone, orderStatus, transactionId, updatedAt, createdAt, orderProducts:List<CartItem>` |
| `CartItem` | `itemId, name, seller, price:Long, discountPercent:Int, image, count:Int, cartStatus` (`CURRENT_CART` or `NEXT_CART`) |
| `ConfirmPurchase` | `orderId, token, transactionId` |
| `Slider` | `_id, image, url, category, priority:Int` |
| `AmazingItem` | `_id, name, seller, price:Long, discountPercent:Int, image` |
| `StoreProduct` | `_id, name, seller, price:Long, discountPercent:Int, image, star:Double` |
| `MainCategory` | `_id, name, image` |
| `SubCategory` | Lists of `Sub` at `tool, digital, mobile, supermarket, fashion, native, toy, beauty, home, book, sport` |
| `Sub` | `_id, count:Int, image, name` |
| `ProductDetail` | All fields nullable. Strings `_id, name, seller, category, categoryId, description`. Numbers `price:Long, star:Double, discountPercent:Int, starCount:Int, viewCount:Int, commentCount:Int, questionCount:Int, agreeCount:Int, agreePercent:Int`. Lists `imageSlider:List<SliderImage>, colors:List<ProductColor>, comments:List<Comment>, priceList:List<Price>`. Object `technicalFeatures:JsonObject`. |
| `SliderImage` | `_id, image, productId` |
| `ProductColor` | `_id, color, code` |
| `Price` | `persianDate, price:Long` |

## Checkout and payment

1. Checkout loads the selected shipping address and requests shipping cost. `setNewOrder` posts the address, user information, total discount, payable price plus shipping and active cart snapshot.
2. Payment starts with `POST request.json`. Its body has `merchant_id`, `amount`, `callback_url` and `description`, all strings. The client converts the order amount from Toman to Rial with checked multiplication by 10 and sends `truelearn://digikala` as the callback URL. The response has `data` with `authority`, `fee:Int`, `fee_type`, `code:Int`, `message` and a top-level `errors:List<Any>`.
3. The app opens `https://www.zarinpal.com/pg/StartPay/` followed by the returned authority in the browser. The exported Android activity validates the callback URI and case-sensitive `Authority` and `Status` fields. Verification requires a match to the pending order, account, merchant and Authority.
4. `POST verify.json` sends `merchant_id`, `authority` and the same converted `amount`, all strings. The response contains `errors:List<Any>` and `data` with `wages:List<Any>, code:Int, message, card_hash, card_pan, ref_id:Long, fee_type, fee:Int, shaparak_fee, order_id`.
5. On accepted verification code and positive gateway reference, the client sends `v1/confirmPurchase` with the order ID, current token and the gateway `ref_id` converted to string. It clears the matching cart only after the storefront reports success. Server-side ownership, reconciliation and idempotency remain unverified. See [security remediation](SECURITY_REMEDIATION.md).

## Postman comparison

- The included [Postman collection](../app/src/main/java/ir/truelearn/digikala/data/remote/digikala_api.postman_collection.json) documents 19 storefront requests against historical host `dig-za0p.onrender.com`. It includes no response examples. Its original host and request structure are preserved. Configure API key, user token and example values in a private Postman environment before use.
- Five requests in the collection omit `lang`, while the Android client sends it on all storefront requests. `getUserAddress` has an empty raw body entry in Postman. Retrofit sends a query-only GET.
- The Postman order body includes `orderDate` and uses `productId` within `orderProducts`. Android omits `orderDate` and its nested `CartItem` sends `itemId` and `cartStatus`. Preserve the Android shape when refactoring unless the owner confirms a different contract.
- Android additionally declares product-by-category, product-by-subcategory, similar products, shipping cost, set user name and three comment routes. The two Zarinpal calls are also absent from the collection.
- Status codes, server validation, error schemas beyond the declared models, authorization enforcement and payment idempotency remain unverified. Confirm with the owner and an authorized integration environment before changing error handling or checkout sequencing.
