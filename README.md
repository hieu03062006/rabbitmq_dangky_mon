Câu 1: Đăng ký 1 môn: Email, Học phí, Thời khóa biểu có đều nhận được thông báo không?

Trả lời: : Có, cả 3 chương trình đều nhận được thông báo. Vì chương trình Đăng ký gửi tin nhắn vào Fanout Exchange (dangky_mon_exchange), còn Email, Học phí, Thời khóa biểu mỗi chương trình dùng một hàng đợi (queue) riêng gắn vào exchange này, nên RabbitMQ sẽ phát bản sao thông báo đến cả 3 hàng đợi.

Minh chứng câu 1:
<img width="3840" height="2160" alt="câu 1" src="https://github.com/user-attachments/assets/622f37d1-edf7-453a-ab7a-26a80ea11267" />


Câu 2: Nếu cả 3 chương trình cùng đọc một hàng đợi thì chuyện gì xảy ra? Vì sao?

Trả lời: Em có thiết kế một kịch bản là đổi tất cả hàng đợi của cả 3 chương trình thành QUEUE_EMAIL sau đó thực hiện đăng kí 3 môn liên tiếp, khi đó nếu cả 3 chương trình cùng đọc 1 hàng đợi thì mỗi thông báo chỉ có duy nhất 1 trong 3 chương trình nhận được vì RabbitMQ chia lần lượt theo kiểu xoay vòng Round-Robin, dẫn đến 2 chương trình còn lại bị mất thông báo đó. Vì một hàng đợi trong RabbitMQ hoạt động theo mô hình Competing Consumers (nhiều consumer cạnh tranh nhau xử lý): mỗi tin nhắn chỉ được giao cho 1 consumer rồi xóa khỏi hàng đợi sau khi xác nhận (ack).

Minh chứng câu 2:
<img width="3840" height="3240" alt="câu 2" src="https://github.com/user-attachments/assets/7863ffd0-6ac8-4130-9f6e-482fc0fa3b9e" />


Câu 3: Tắt Học phí, đăng ký 5 môn rồi bật lại: Học phí có nhận đủ 5 không? Nếu mất thì sửa thế nào?

Trả lời: Có,Học phí nhận đủ 5 thông báo vì queue_hoc_phi là hàng đợi cố định, durable = true, autoDelete = false nên tin nhắn vẫn được giữ lại trên RabbitMQ khi consumer tắt. Nếu bị mất thì sửa bằng cách: dùng hàng đợi có tên cố định, thiết lập durable = true, exclusive = false, autoDelete = false; khai báo exchange durable = true; gửi tin nhắn với thuộc tính bền vững (PERSISTENT_TEXT_PLAIN) và dùng xác nhận thủ công (manual ack).

Minh chứng câu 3:
<img width="3840" height="2160" alt="câu 3" src="https://github.com/user-attachments/assets/c1cddf57-0513-46d5-b21c-626c78a7facd" />


Câu 4: Muốn thêm chương trình Thống kê sĩ số từng môn, có phải sửa chương trình Đăng ký không? 

Trả lời : Không cần sửa chương trình Đăng ký. Nhờ mô hình Publish/Subscribe (Fanout Exchange) tạo sự tách rời (loose coupling), chương trình Đăng ký chỉ gửi thông báo lên exchange mà không cần biết có bao nhiêu consumer. Chỉ cần viết thêm chương trình Thống kê sĩ số, tạo một queue riêng và bind vào    dangky_mon_exchange là nhận được thông báo.

Minh chứng câu 4:
<img width="3840" height="1080" alt="câu 4" src="https://github.com/user-attachments/assets/e88a00cf-4496-4827-a48f-4089adf4e4b8" />


Câu 5: Một thông báo bị gửi 2 lần: học phí có bị cộng 2 lần không? Sửa thế nào?

Trả lời gợi ý: Có, nếu không kiểm tra trùng lặp thì khi gửi lại thông báo cũ, Học phí sẽ bị cộng 2 lần. Cách sửa (đảm bảo tính lũy đẳng — Idempotency): Dựa vào mã riêng của thông báo (maThongBao), consumer lưu lại danh sách các maThongBao đã xử lý (ví dụ của em dùng Set<String>, thực tế lưu vào Database/Redis). Khi nhận thông báo, nếu maThongBao đã có trong danh sách thì bỏ qua, không cộng tiền lại.

Minh chứng câu 5:
<img width="3840" height="2160" alt="câu 5" src="https://github.com/user-attachments/assets/2877e170-38a8-4fb8-ad91-7fef4513e977" />
