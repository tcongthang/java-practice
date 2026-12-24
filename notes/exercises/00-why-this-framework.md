# 00 · Framework này build để làm gì?

## 1. Vấn đề thực tế
Một công ty có **sản phẩm** (website bán hàng, app đặt phòng...). Mỗi lần dev sửa code, tester phải kiểm tra lại:
- Đăng nhập còn chạy không? Đặt hàng còn đúng giá không? API còn trả đúng dữ liệu không?

**Làm tay (manual):** mở trình duyệt / Postman, bấm từng bước, so sánh bằng mắt.
- 1 lần thì ổn. Nhưng 200 test case × mỗi ngày × mỗi lần deploy → **chậm, chán, dễ sót**.

**Automation:** viết code làm đúng các bước đó, máy chạy 200 test trong vài phút, báo đỏ/xanh.

## 2. Vì sao cần "framework", không chỉ viết test?
Nếu mỗi test tự viết mọi thứ (đọc config, mở browser, gọi URL...) → code lặp lại, sửa 1 chỗ phải sửa 200 file.
**Framework = phần dùng chung**, viết 1 lần, mọi test dùng lại:

| Tầng | Làm gì | Ví dụ trong project | Nếu không có |
|---|---|---|---|
| **Config** | URL, browser, timeout đọc từ file, đổi bằng `-D` | `ConfigReader`, `config.properties` | URL viết cứng trong 200 file |
| **Base test** | setup/teardown chung (load config, set baseURI, mở/đóng browser) | `BaseTest`, `BaseApiTest`, `BaseUiTest` | mỗi test tự setup |
| **Models (POJO)** | dữ liệu dạng object Java thay vì chuỗi JSON | `Booking`, `Product` | chuỗi JSON dài, dễ gõ sai |
| **Clients (API)** | gói các lời gọi API thành method | `BookingClient.create(booking)` | lặp `given().when().post(...)` khắp nơi |
| **Pages (UI)** | gói thao tác trên 1 trang thành method | `LoginPage.login(user, pass)` | locator rải khắp test, UI đổi là vỡ hết |
| **Utils** | hàm nhỏ dùng lại | `PriceParse`, `ScreenshotUtils` | copy-paste |
| **Reporting** | báo cáo ai đọc cũng hiểu | Allure, `ReportBuilder` | chỉ có "Tests run: 13" |
| **Tests** | chỉ chứa **kịch bản + kiểm tra** | `CreateBookingTest`, `LoginTest` | — |

👉 Test tốt đọc giống kịch bản manual: *"tạo booking → kiểm tra lưu đúng"*, không thấy chi tiết kỹ thuật.

## 3. Sản phẩm dùng để luyện
| Loại | Sản phẩm | URL | Tài liệu |
|---|---|---|---|
| API | Restful Booker: hệ thống **đặt phòng khách sạn** | https://restful-booker.herokuapp.com | https://restful-booker.herokuapp.com/apidoc/index.html |
| UI | Sauce Demo: website **bán hàng** | https://www.saucedemo.com | user `standard_user`, pass `secret_sauce` |

⚠️ Cả hai là sản phẩm **public dùng chung**, dữ liệu bị reset thường xuyên → mỗi test **tự tạo dữ liệu của mình**.

## 4. Mỗi bài tập đi theo 7 bước (file mẫu: `_TEMPLATE.md`)
1. **Mục đích**: test này bảo vệ chức năng gì của sản phẩm? Hỏng thì người dùng bị gì?
2. **Làm tay (manual)**: tự làm bằng trình duyệt / curl / Postman, ghi lại kết quả thật.
3. **Hiểu API/trang**: request gồm gì, response gồm gì, mã lỗi nào.
4. **Thiết kế test**: các bước + kết quả mong đợi (viết bằng lời trước, chưa code).
5. **Code (phiên bản chạy được)**: làm cho xanh, chưa cần đẹp.
6. **Kiểm chứng**: cố tình làm test fail để chắc test thật sự kiểm tra; xem Allure.
7. **Tối ưu (refactor)**: thấy chỗ bất tiện → đưa vào framework (POJO, client, page...). Học Java core ở bước này.

Cuối mỗi bài: Q&A phỏng vấn + câu ôn tập (ghi vào `notes/interview-qa-oop-stream.md`).

## 5. Những gì đã build (đọc lại mục đích)
| Phần | Mục đích |
|---|---|
| `pom.xml` | khai báo thư viện (TestNG, RestAssured, Selenium, Allure) để Maven tự tải |
| `suites/*.xml` | chọn nhóm test để chạy (smoke nhanh, regression đầy đủ, api) |
| `ConfigReader` + `config.properties` | đổi môi trường/URL không cần sửa code |
| `ConfigException` | thiếu file config → báo lỗi rõ ràng, dừng sớm |
| `BaseTest` | load config **1 lần** cho cả suite |
| `BaseApiTest` | set URL gốc của API + gắn Allure cho mọi API test |
| `PriceParse` | đổi giá `"$29.99"` trên web thành số để so sánh / sắp xếp (dùng ở UI) |
| `HealthCheckTest` (API-01) | kiểm tra server sống trước khi chạy test khác |
