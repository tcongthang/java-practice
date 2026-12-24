# API-04 · Tạo booking (đặt phòng)

## 1. Mục đích
- **Chức năng được bảo vệ:** khách đặt phòng khách sạn → hệ thống phải **lưu đúng** thông tin khách gửi.
- **Nếu hỏng:** khách đặt ngày 01→05 mà hệ thống lưu 01→06 → tính tiền sai, phòng bị trùng. Đây là chức năng **quan trọng nhất** của sản phẩm.
- **Vì sao làm bây giờ:** các bài xem / sửa / xoá (API-05 → API-11) đều **cần một booking có sẵn**, và booking đó do bài này tạo ra.

## 2. Làm tay (manual), trước khi code
Làm lần lượt, ghi lại kết quả vào cột cuối.

| Bước | Làm gì | Kết quả mong đợi (đã thử thật) | Bạn thấy |
|---|---|---|---|
| 1 | Mở tài liệu: https://restful-booker.herokuapp.com/apidoc/index.html → mục **Booking - CreateBooking** | thấy danh sách field cần gửi + ví dụ response | |
| 2 | Mở https://restful-booker.herokuapp.com/booking trong Chrome | danh sách `{"bookingid": ...}` (chỉ có id) | |
| 3 | Mở 1 booking bất kỳ: `https://restful-booker.herokuapp.com/booking/<id>` (lấy id từ bước 2) | thấy đủ 6 thông tin của 1 booking | |
| 4 | Tạo booking bằng terminal (lệnh bên dưới) | `HTTP/2 200` + `bookingid` + dữ liệu bạn gửi | |
| 5 | Mở `https://restful-booker.herokuapp.com/booking/<bookingid của bước 4>` | đúng dữ liệu bạn vừa gửi → **hệ thống lưu đúng** | |
| 6 | Gửi lại nhưng **chỉ có firstname** (lệnh bên dưới) | `500` (API không kiểm tra dữ liệu, đáng lẽ là 400 → **bug**, xem API-12) | |
| 7 | Gửi đủ dữ liệu nhưng **bỏ header Content-Type** | `500` | |
| 8 | Gửi với key **gõ sai** `"firstnam"` | `500` | |

**Lệnh bước 4** (copy nguyên vào Terminal):
```bash
curl -i -X POST https://restful-booker.herokuapp.com/booking \
  -H 'Content-Type: application/json' -H 'Accept: application/json' \
  -d '{"firstname":"Jim","lastname":"Brown","totalprice":111,"depositpaid":true,"bookingdates":{"checkin":"2026-01-01","checkout":"2026-01-05"},"additionalneeds":"Breakfast"}'
```
**Lệnh bước 6:**
```bash
curl -i -X POST https://restful-booker.herokuapp.com/booking -H 'Content-Type: application/json' -d '{"firstname":"Jim"}'
```
Đọc lệnh curl: `-X POST` = method · `-H` = header · `-d` = body · `-i` = in cả status và header của response.

👉 Sau bước 5 bạn đã **test tay xong API-04**. Automation chỉ là bắt máy làm lại đúng bước 4 + 5 và tự so sánh.

## 3. Hiểu API
**Request**
| Phần | Giá trị | Ý nghĩa |
|---|---|---|
| Method | `POST` | tạo mới (GET chỉ đọc) |
| URL | `https://restful-booker.herokuapp.com` + `/booking` | URL gốc nằm trong `config.properties` (apiBaseUrl), path là `/booking` |
| Header | `Content-Type: application/json` | báo server: "body là JSON" |
| Body | 6 field: `firstname`, `lastname` (text), `totalprice` (số), `depositpaid` (true/false), `bookingdates` {`checkin`, `checkout`} (ngày `yyyy-MM-dd`), `additionalneeds` (text) | thông tin đặt phòng |

**Response (200)**
```json
{ "bookingid": 1455,
  "booking": { "firstname":"Jim", "lastname":"Brown", "totalprice":111, "depositpaid":true,
               "bookingdates":{"checkin":"2026-01-01","checkout":"2026-01-05"}, "additionalneeds":"Breakfast" } }
```
- `bookingid`: mã booking mới (mỗi lần một số khác → **không bao giờ viết cứng** id trong test)
- `booking`: dữ liệu server đã lưu → phải **giống** dữ liệu đã gửi

**Lỗi (đã thử thật):** thiếu field → 500 · thiếu Content-Type → 500 · key sai → 500.

## 4. Thiết kế test (bằng lời)
| # | Bước | Kết quả mong đợi | Assert |
|---|---|---|---|
| 1 | Gửi POST /booking với booking "Jim Brown" | thành công | status = 200 |
| 2 | Đọc response | có mã booking mới | `bookingid` không null |
| 3 | So sánh dữ liệu lưu với dữ liệu gửi | giống nhau | `booking.firstname` = "Jim" (version 1: chỉ 1 field) |

## 5. Code: version 1 (chuỗi JSON thô, làm cho chạy được)
**File:** `framework/src/test/java/framework/api/CreateBookingTest.java` (đã có khung + hint).

| Bước | Làm gì | Hint |
|---|---|---|
| 5.1 | Class kế thừa class base API | để `baseURI` đã được set sẵn (xem `BaseApiTest`) |
| 5.2 | Tạo 1 method `@Test` | đặt tên nói rõ kỳ vọng, ví dụ "createBookingReturnsSavedData" |
| 5.3 | Tạo biến `String` chứa đúng body của bước 4 manual | dấu `"` trong String Java phải viết `\"`; hoặc tra "Java text block" (`"""`) |
| 5.4 | `given()`: khai báo content type JSON + body | method có tên giống header `Content-Type`; kiểu JSON có sẵn trong `io.restassured.http.ContentType` |
| 5.5 | `when()`: method + path | giống bước 4 manual |
| 5.6 | `then()`: status | số ở bước 4 manual |
| 5.7 | `then()`: `bookingid` không null, `booking.firstname` = "Jim" | `body("tên.field", matcher)`; matcher lấy từ `org.hamcrest.Matchers` |
| 5.8 | Thêm class vào suite | ✅ đã thêm sẵn vào nhóm API trong `regression.xml` và `api.xml` |

**Done when:** `mvn clean test -Dsuite=suites/api.xml` → `Tests run: 2, Failures: 0`.

## 6. Kiểm chứng
1. Đổi kỳ vọng `"Jim"` thành `"Tom"` → chạy → phải **fail** với thông báo có `Expected: "Tom"` và `Actual: "Jim"`. Rồi sửa lại.
2. `allure serve target/allure-results` → mở test → xem **Request** (body bạn gửi) và **Response** (bookingid mới).
3. Mở `https://restful-booker.herokuapp.com/booking/<bookingid trong Allure>` trên Chrome → thấy booking test vừa tạo.

## 7. Tối ưu (sau khi xanh): tự trả lời trước
| Câu hỏi | Bất tiện | Giải pháp (bài sau) | Java core học được |
|---|---|---|---|
| Muốn kiểm tra đủ 6 field: thêm bao nhiêu dòng? | dài, lặp | so sánh cả object 1 dòng | `equals` / `hashCode` |
| Gõ sai key `"firstnam"`: compiler có báo không? | lỗi chỉ lộ lúc chạy (500) | field Java: gõ sai là compile lỗi | POJO, encapsulation |
| API-05 → API-11 cần lại booking này: copy chuỗi? | copy-paste | tạo booking bằng code dễ đọc | Builder, static nested class |
| Assert fail in ra gì nếu so 2 object? | khó đọc | in đẹp | `toString` |

→ Đây chính là lý do của **API-04 version 2: POJO `Booking`**. Chỉ bắt đầu khi bạn trả lời được 4 câu trên bằng lời của mình.

## 8. Câu hỏi phỏng vấn
1. POST và GET khác nhau thế nào? Vì sao tạo booking dùng POST?
2. Vì sao không viết cứng `bookingid` trong test?
3. Header `Content-Type` dùng để làm gì?
4. API trả 500 khi thiếu field. Đúng hay sai? Bạn báo bug thế nào?
5. Vì sao test trên API dùng chung phải tự tạo dữ liệu?
6. Test manual bước 4–5 và test automation khác nhau ở điểm nào?
