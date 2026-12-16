# UniLife

Ứng dụng Android cho môn Lập trình di động. Sinh viên quản lý môn học, lịch tuần, công việc, ghi chú và tài liệu. Dữ liệu của từng tài khoản được lưu trên thiết bị bằng SQLite.

## Chạy từ Android Studio

1. Mở thư mục chứa `settings.gradle`. Dùng Android Studio hỗ trợ Android Gradle Plugin 9.3.3, Android SDK Platform 37 và JDK 25 cho Gradle Daemon. Dự án có sẵn Gradle Wrapper 9.5.0.
2. Trong SDK Manager, cài Android SDK Platform-Tools và SDK Platform 37. Để Android Studio tạo `local.properties` theo vị trí SDK trên máy.
3. Đồng bộ Gradle với kết nối Internet trong lần chạy đầu. Chọn module `app` và máy ảo hoặc điện thoại Android 8.1 (API 27) trở lên. Với máy thật, bật gỡ lỗi USB và cho phép máy tính kết nối.
4. Nhấn Run. Đăng ký một tài khoản trong ứng dụng rồi đăng nhập. Tài khoản chỉ có trên thiết bị vừa đăng ký.

## Build và kiểm thử trên Windows

Mở PowerShell tại thư mục dự án. Đặt JAVA_HOME tới JDK đã cài nếu lệnh java chưa có trong PATH.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
.\gradlew.bat :app:installDebug
```

Lệnh thứ hai cần thiết bị hoặc máy ảo đang kết nối. APK nằm ở `app/build/outputs/apk/debug/app-debug.apk`. Mở `app/build/reports/tests/testDebugUnitTest/index.html` để xem kết quả JUnit và Robolectric.

## Nhập thời khóa biểu PDF

Trong Lịch học, chọn nhập PDF, mở tệp thời khóa biểu dạng lưới tuần có văn bản ở trang đầu. Kiểm tra các buổi đã chọn và ngày kết thúc học kỳ. Tệp scan dạng ảnh chưa được hỗ trợ.

- **Gộp lịch** là lựa chọn mặc định. Ứng dụng giữ lịch đã nhập tay và chỉ thêm buổi mới. Nếu mã môn sau chuẩn hóa, thứ, giờ bắt đầu và giờ kết thúc đều giống nhau, ứng dụng giữ buổi cũ kể cả khi phòng khác.
- **Thay toàn bộ** xóa lịch cũ của tài khoản hiện tại rồi ghi các buổi đã chọn trong cùng giao dịch. Chỉ dùng khi muốn đổi toàn bộ lịch. Hai lựa chọn xuất hiện khi đã có lịch.
- Nếu hai buổi giao nhau, chọn **Quay lại** để sửa hoặc **Vẫn lưu** để giữ cả hai. Hai buổi nối tiếp nhau không gây cảnh báo.

## Thử gộp trên tài khoản riêng

Thêm một buổi thủ công rồi nhập PDF có môn khác trùng giờ với buổi đó. Chọn Gộp lịch, nhấn Lưu và chọn Quay lại. Kiểm tra lịch cũ còn nguyên. Lặp lại và chọn Vẫn lưu, mở lịch tuần để kiểm tra cả hai buổi. Nhập lại cùng tệp để xác nhận số buổi không tăng. Dùng tài khoản thử khi kiểm tra Thay toàn bộ.
