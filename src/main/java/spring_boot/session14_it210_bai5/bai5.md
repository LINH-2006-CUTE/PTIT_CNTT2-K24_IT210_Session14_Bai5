PHẦN 1: THIẾT KẾ KIẾN TRÚC (ARCHITECTURE DESIGN)

1. Xác định các Module (Entity)
   Wallet (Ví điện tử): Quản lý nguồn tiền của khách hàng. Gồm id, balance (số dư).
   Product (Sản phẩm): Chứa thông tin giá và đặc biệt là vendorId để biết tiền sẽ chảy về đâu.
   Vendor (Nhà cung cấp): Quản lý doanh thu riêng biệt. Gồm id, name, totalRevenue.
   Order & OrderDetail: Lưu trữ lịch sử giao dịch. Một Order (đơn hàng tổng) sẽ chứa nhiều OrderDetail (từng món hàng từ
   các nhà cung cấp khác nhau).

2. Luồng dữ liệu (Data Flow)
   Giao diện (Console/Web): Tiếp nhận danh sách các sản phẩm khách muốn mua và mã ví tiền.
   Tầng Service (Nghiệp vụ): * Mở một Transaction tổng (REQUIRED).
   Kiểm tra số dư ví có đủ cho tổng đơn hàng hay không.
   Duyệt qua từng sản phẩm: Trừ kho sản phẩm -> Cộng doanh thu cho Vendor tương ứng.
   Trừ tiền ví khách hàng.
   Tầng DAO/Repository: Thực hiện các câu lệnh SQL (Update/Insert) xuống Database dưới sự kiểm soát của Transaction.

PHẦN 2: PHÂN TÍCH RỦI RO (EDGE CASES)

1. Kịch bản lỗi "Thanh toán dở dang" (Partial Failure)
   Tình huống: Khách mua hàng của Vendor A và Vendor B. Thanh toán cho A thành công, nhưng khi đến lượt Vendor B thì hệ
   thống bị lỗi (hết hàng đột ngột hoặc lỗi kết nối).
   Giải pháp: Sử dụng tính Nguyên tử (Atomicity) của Transaction. Toàn bộ các bước phải cùng thành công hoặc cùng thất
   bại (Rollback). Tiền của khách sẽ được hoàn lại 100% nếu có bất kỳ lỗi nào xảy ra ở giữa quá trình.

2. Kịch bản lỗi "Mất kết nối Database" (Connection Lost)
   Tình huống: Sau khi trừ tiền ví khách thành công, Database bị ngắt kết nối ngay trước khi kịp cộng tiền cho Vendor.
   Rủi ro: Tiền "biến mất" khỏi hệ thống (khách mất tiền nhưng Vendor không thấy doanh thu).
   Giải pháp: Hibernate Transaction đảm bảo rằng nếu lệnh commit() chưa được thực thi và xác nhận bởi Database, mọi thay
   đổi trước đó chỉ nằm ở bộ nhớ tạm và sẽ bị hủy bỏ khi kết nối bị ngắt.

3. Kịch bản lỗi "Nhập dữ liệu sai/âm" (Invalid Input)
   Tình huống: Khách hàng cố tình nhập số tiền âm hoặc mua số lượng sản phẩm không hợp lệ qua các công cụ can thiệp.
   Giải pháp: Triển khai khối Validation nghiêm ngặt trước khi bắt đầu Transaction. Sử dụng try-catch để bắt các ngoại
   lệ
   về logic và đảm bảo hệ thống không bị "văng" (crash) mà luôn trả về thông báo lỗi thân thiện.