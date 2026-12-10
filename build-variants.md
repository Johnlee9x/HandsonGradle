# Hiểu build variant trong YConnect Gen2 Android

Một build variant là một bản app cụ thể mà Gradle có thể tạo từ cùng một codebase.
Khi chọn `stagingDebug`, bạn chọn cấu hình `staging` và cách đóng gói `debug` cùng lúc.

## Hai phần tạo nên một build variant

| Thành phần | Câu hỏi cần trả lời | Cấu hình trong dự án |
| --- | --- | --- |
| Product flavor | App dùng bộ cấu hình nào? | `dev`, `staging`, `preprod`, `production`, `support` |
| Build type | App được đóng gói như thế nào? | `debug` cho phép gỡ lỗi. `release` bật minify và thu gọn tài nguyên. |

Module `:app` đặt cả 5 flavor vào một nhóm (`flavor dimension`) tên `default`.
Mỗi bản build chọn một flavor từ nhóm này và một build type, tạo ra 5 × 2 = 10 tổ hợp.

## Theo dấu một bản build `stagingDebug`

```bash
./gradlew :app:assembleStagingDebug
```

1. Gradle đọc danh sách flavor dùng chung từ [`BuildConfigDefault.buildVariants`](../../yconnect/YConnectGen2Android/buildSrc/src/main/kotlin/BuildVariantConfig.kt) trong `buildSrc`.
2. [`:app`](../../yconnect/YConnectGen2Android/app/build.gradle.kts) dùng cấu hình `staging` để đặt `applicationId`, phiên bản và các giá trị đưa vào manifest, ví dụ `cloudFrontHost`.
3. [`:core`](../../yconnect/YConnectGen2Android/core/build.gradle.kts) dùng cùng flavor để sinh các trường `BuildConfig` và string resource riêng cho `staging`.
4. Android Gradle Plugin tự chọn biến thể tương ứng của các module có cùng flavor và build type, ví dụ `:core` và [`:feature-home`](../../yconnect/YConnectGen2Android/feature-home/build.gradle.kts) đều dùng `stagingDebug`.
5. Bản app lấy phần dùng chung từ `app/src/main/` và phần dành cho flavor từ `app/src/staging/`. Ví dụ, cấu hình Firebase cho staging nằm trong [`google-services.json`](../../yconnect/YConnectGen2Android/app/src/staging/google-services.json).
6. Build type `debug` cho phép gắn debugger và tắt minify, resource shrinking khi đóng gói.

## Khi nào chọn bản nào?

| Tình huống | Variant | Lý do |
| --- | --- | --- |
| Điều tra lỗi trên staging bằng breakpoint | `stagingDebug` | Dùng cấu hình staging và cho phép gỡ lỗi. |
| Kiểm tra lỗi chỉ xuất hiện khi bật tối ưu mã | `stagingRelease` | Giữ flavor staging và áp dụng cách đóng gói release. |
| Tạo bản release cho production | `productionRelease` | Kết hợp cấu hình production với cách đóng gói release. |

Khi so sánh `stagingDebug` với `stagingRelease`, bạn giữ nguyên flavor để xem ảnh hưởng của build type.
Khi so sánh `stagingDebug` với `devDebug`, bạn giữ nguyên build type để xem ảnh hưởng của cấu hình flavor.

## Mở file nào khi cần tìm cấu hình?

- **Các flavor và cấu hình theo flavor** — [`buildSrc/src/main/kotlin/`](../../yconnect/YConnectGen2Android/buildSrc/src/main/kotlin/), gồm danh sách dùng chung và các file như `BuildVariantConfigStaging.kt`.
- **Cách đóng gói app, phiên bản và manifest placeholder** — [`app/build.gradle.kts`](../../yconnect/YConnectGen2Android/app/build.gradle.kts).
- **Giá trị đưa vào `BuildConfig` và tài nguyên của core** — [`core/build.gradle.kts`](../../yconnect/YConnectGen2Android/core/build.gradle.kts).

## Tài liệu chính thức

- Android Developers giải thích cách kết hợp flavor với build type, hợp nhất source set và ghép variant giữa các module. [Configure build variants](https://developer.android.com/build/build-variants)
- Gradle giải thích cách chia sẻ cấu hình build qua thư mục `buildSrc`. [Sharing Build Logic using buildSrc](https://docs.gradle.org/current/userguide/sharing_build_logic_between_subprojects.html)

Tên các flavor, nhóm `default` và cấu trúc `BuildConfigDefault` là cách repo áp dụng các cơ chế trên.

## Cách HandsonGradle áp dụng mô hình này

HandsonGradle dùng chung năm flavor `dev`, `staging`, `preprod`, `production` và `support` cho `:app`, `:greeting` và `:core:designsystem`. Các module đọc danh sách từ [`BuildVariantConfig.kt`](buildSrc/src/main/kotlin/buildlogic/BuildVariantConfig.kt). Khi build `:app:assembleStagingDebug`, Gradle chọn `stagingDebug` của hai module thư viện để ghép vào APK.

`productionRelease` dùng application ID gốc `com.duylee.handsongradle`. Các flavor khác thêm hậu tố theo tên flavor. Các bản debug thêm `.debug`, nên `stagingDebug` có ID `com.duylee.handsongradle.staging.debug`. Các bản release bật minify và thu gọn tài nguyên. Ký bản phát hành cần cấu hình signing riêng.

Các module nhận `BuildConfig.ENVIRONMENT`. `:app` cũng ghi môi trường vào manifest, còn `:greeting` sinh tài nguyên `greeting_build_environment`. Cấu hình hiện dùng tên flavor để phân biệt môi trường. Endpoint và Firebase cần giá trị riêng của HandsonGradle khi tích hợp dịch vụ.

```bash
./gradlew :app:assembleStagingDebug
./gradlew :app:assembleProductionRelease
./gradlew :app:testStagingDebugUnitTest
./gradlew qualityCheck
```

`qualityCheck` chạy Android Lint trên `stagingDebug` cùng Detekt và Ktlint cho cả ba module.
