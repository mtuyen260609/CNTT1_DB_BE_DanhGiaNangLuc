# Bài làm CinemaBox – Database + Backend

Họ tên:Đỗ Minh Tuyến
Mã sinh viên:PTIT-HN-020
Lớp:CNTT1

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [x] I1  - [x] I2  - [x] I3  - [ ] Endpoint GET /api/bookings/{id}
- [ ] F1  - [ ] F2  - [ ] F3  - [ ] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có):

## Pha 2 (được dùng AI)

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Dùng PESSIMISTIC_WRITE để khóa dòng suất chiếu trong transaction. 
Các lượt đặt cùng suất phải chờ nhau và kiểm tra số ghế sau khi lấy khóa; các suất khác nhau dùng khóa riêng. 
Test concurrentBookingsDoNotOversell cho 10 luồng tranh 5 ghế, kỳ vọng đúng 5 lượt thành công. 
Đã chạy Gradle test thành công: 5 test, không lỗi.

### Cách bạn hoàn tác khi thanh toán lỗi

Đặt vé chạy trong @Transactional. 
PaymentFailedException là RuntimeException và được truyền ra ngoài service nên toàn bộ thay đổi số ghế được rollback, không lưu vé mới. 
Handler chuyển lỗi thành HTTP 402 PAYMENT_FAILED.

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

Lớp BookingServiceTest:
- paymentFailureRollsBack: thanh toán quá hạn mức không thay đổi ghế hay số booking.
- goldDiscountAndCancel: GOLD giảm 15%, làm tròn xuống; hủy trả ghế và hủy lần hai bị từ chối.
- concurrentBookingsDoNotOversell: 10 luồng tranh 5 ghế, đúng 5 thành công và ghế còn lại bằng 0.

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Hoàn thiện bài, giữ comment, code đơn giản | Bổ sung SQL và API theo controller/service/repository | Giữ cấu trúc mẫu, không đổi dependencies hay cổng thanh toán |
| 2 | Chống bán vượt ghế | Khóa bi quan trên dòng suất chiếu | Chọn vì dễ hiểu; kiểm chứng bằng concurrentBookingsDoNotOversell |
| 3 | Kiểm tra rollback và hủy vé | Transaction và test tích hợp | Kiểm chứng bằng paymentFailureRollsBack và goldDiscountAndCancel; đã chạy cả 5 test xanh |

## Ghi chú hoàn thiện

Chạy tại thư mục cinemabox: `.\gradlew.bat test bootJar`. Chạy ứng dụng: `.\gradlew.bat bootRun`.

Kết quả kiểm tra: `test bootJar --offline` BUILD SUCCESSFUL; 5 test chạy xanh. JAR: `build/libs/cinemabox.jar`.
