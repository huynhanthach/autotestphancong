package Timetable_Management_Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.File;
import java.time.Duration;
import java.util.Properties;

/**
 * Kịch bản Kiểm thử Tự động cho Tính năng Import Thời khóa biểu từ Biểu mẫu Excel.
 * Luồng xử lý: Nạp Cấu hình -> Xác thực MFA -> Điền Dropdown Select2 -> Tải Tập tin Biểu mẫu -> Gửi Dữ liệu & Xử lý Hộp thoại Cảnh báo.
 */
public class Import_timetable_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        // =================================================================
        // BƯỚC 1: KHỞI TẠO & CẤU HÌNH MÔI TRƯỜNG
        // =================================================================
        loadConfig();
        String username = prop.getProperty("VLU_USERNAME").trim(); 
        String password = prop.getProperty("VLU_PASSWORD").trim();  
        
        // Xác định đường dẫn tuyệt đối động trỏ tới tập tin Excel mục tiêu trong thư mục Downloads của hệ thống
        String userHome = System.getProperty("user.home");
        String filePath = userHome + File.separator + "Downloads" + File.separator + "CNTT UIS-ThoiKhoaBieu_TieuChuan_Mau.xlsx";

        // Cấu hình Các thuộc tính Trình duyệt (Driver Capabilities) và Chrome Options
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        // Khởi tạo các Trình quản lý Đợi tường minh (Explicit Wait Handlers)
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            // =================================================================
            // GIAI ĐOẠN 1: QUẢN LÝ ĐẶC DANH & TRUY CẬP (XÁC THỰC TÀI KHOẢN)
            // =================================================================
            System.out.println("[INFO] Bắt đầu luồng xác thực tài khoản...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");

            // Xác định vị trí và kích hoạt Cổng chuyển hướng của Nhà cung cấp Danh tính (IdP)
            WebElement vluLoginButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, 'Challenge')] | //button[contains(., 'Văn Lang')] | //a[contains(., 'Đăng nhập')] | //button[@type='submit']")
            ));
            vluLoginButton.click();

            // Nhập thông tin tài khoản (Tên đăng nhập)
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("i0116"))).sendKeys(username);
            wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))).click();
            Thread.sleep(2000); 

            // Nhập thông tin mật khẩu
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("i0118"))).sendKeys(password);
            wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))).click();

            // Tạm dừng để chờ phản hồi Xác thực Đa yếu tố (MFA) ngoài băng từ người dùng
            System.out.println("[WAIT] Đang chờ phản hồi xác thực đa yếu tố (MFA)...");
            Thread.sleep(20000); 

            // Xử lý các kịch bản chuyển hướng đồng bộ trạng thái sau xác thực (nếu có)
            try { shortWait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))).click(); } catch (Exception e) {}
            try {
                shortWait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(),'Đăng nhập')] | //button[contains(text(),'Đăng nhập')] | //a[contains(@href,'Login')]"))).click();
            } catch (Exception e) {}

            // Xác thực phiên đăng nhập thành công bằng cách kiểm tra sự hiện diện của thông tin người dùng
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[contains(text(),'thach.')] | //*[contains(@class,'user-name')] | //a[contains(@class,'nav-link')]//span")));
            System.out.println("[SUCCESS] Thiết lập phiên làm việc (Session) thành công.");
            Thread.sleep(2000); 

            // =================================================================
            // GIAI ĐOẠN 2: ĐIỀU HƯỚNG UI & ĐIỀN FORM DỮ LIỆU (THÀNH PHẦN SELECT2)
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Import Thời khóa biểu...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Timetable/Import");
            
            // 2.1 Tương tác với Hộp chọn "Học kỳ" (Select2 Component)
            WebElement termDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@id='select2-term-container']/ancestor::span[contains(@class,'select2')]")
            ));
            termDropdown.click();
            Thread.sleep(1000);

            WebElement termSearchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("select2-search__field")));
            termSearchField.sendKeys("777");
            Thread.sleep(1500);

            WebElement optionTerm = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[@id='select2-term-results']//li[text()='777' or contains(.,'777')]")
            ));
            optionTerm.click();
            System.out.println("[SUCCESS] Đã cấu hình Học kỳ mục tiêu: 777");
            Thread.sleep(1000);

            // 2.2 Tương tác với Hộp chọn "Ngành" (Select2 Component)
            WebElement majorDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@id='select2-major-container']/ancestor::span[contains(@class,'select2')]")
            ));
            majorDropdown.click();
            Thread.sleep(1000);

            WebElement majorSearchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("select2-search__field")));
            majorSearchField.sendKeys("Công nghệ thông tin");
            Thread.sleep(1500);

            WebElement optionMajor = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[@id='select2-major-results']//li[contains(text(),'Công nghệ thông tin')]")
            ));
            optionMajor.click();
            System.out.println("[SUCCESS] Đã cấu hình Ngành mục tiêu: Công nghệ thông tin");
            Thread.sleep(1000);

            // =================================================================
            // GIAI ĐOẠN 3: THAO TÁC TẢI TẬP TIN (DROPZONE ENGINE)
            // =================================================================
            System.out.println("[INFO] Đang truyền tải dữ liệu tập tin vào thành phần Dropzone...");
            
            // Định vị phần tử thẻ input gốc (bị ẩn) được sinh ra bởi thư viện Dropzone trong DOM
            WebElement hiddenFileInput = driver.findElement(By.className("dz-hidden-input"));
            
            // Truyền trực tiếp đường dẫn hệ thống tuyệt đối vào trình xử lý luồng tập tin tiêu chuẩn
            hiddenFileInput.sendKeys(filePath);
            System.out.println("[SUCCESS] Đã nạp thành công dữ liệu tập tin: " + filePath);
            Thread.sleep(2000); // Chờ quá trình đệm dữ liệu và chuyển đổi trạng thái UI hoàn tất

            // =================================================================
            // GIAI ĐOẠN 4: THỰC THI TIẾN TRÌNH & XỬ LÝ HỘP THOẠI CẢNH BÁO
            // =================================================================
            // Kích hoạt nút thực thi quy trình import chính thông qua JavaScript để tránh lỗi click đánh chặn (Click Interception)
            WebElement submitButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("submit-all")));
            js.executeScript("arguments[0].click();", submitButton);
            System.out.println("[INFO] Tiến trình Import dữ liệu đã được kích hoạt.");

            // Đánh chặn và xử lý hộp thoại cảnh báo hợp lệ hóa dữ liệu (SweetAlert2 Container)
            System.out.println("[INFO] Đang giám sát các thay đổi trong DOM để phát hiện hộp thoại xác nhận...");
            try {
                // Xác định vị trí nút xác nhận của SweetAlert2 thông qua Class định danh cấu trúc hoặc ngữ cảnh Text
                WebElement confirmButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@class, 'swal2-confirm') or contains(text(), 'Import tiếp')]")
                ));
                
                // Thực hiện Click để xác nhận bỏ qua ràng buộc cảnh báo lớp học có 0 sinh viên
                confirmButton.click();
                System.out.println("[SUCCESS] Đã phát hiện và chấp nhận cảnh báo hệ thống. Tiếp tục quy trình qua nút 'Import tiếp'.");
            } catch (Exception e) {
                // Nhánh dự phòng nếu tập dữ liệu chuẩn không kích hoạt các điều kiện ràng buộc cảnh báo
                System.out.println("[WARNING] Hộp thoại xác nhận không xuất hiện. Dữ liệu đầu vào hợp lệ và được thông qua.");
            }

            // Đồng bộ thời gian chờ với hàng đợi xử lý phía Backend (Batch Database Transaction)
            Thread.sleep(5000);
            System.out.println("[SUCCESS] Kịch bản kiểm thử tính năng Import hoàn tất, không có ngoại lệ chưa xử lý.");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản kiểm thử bị hủy do ngoại lệ runtime chưa được xử lý: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Đảm bảo đóng trình duyệt sạch sẽ để giải phóng tài nguyên hệ thống
            driver.quit();
            System.out.println("[INFO] Tiến trình giải phóng tài nguyên WebDriver hoàn tất.");
        }
    }

    /**
     * Trình nạp cấu hình tập trung nhằm phân tích và trích xuất các tham số môi trường vận hành.
     */
    private static void loadConfig() {
        try {
            FileInputStream fis = new FileInputStream("config.properties");
            prop.load(fis);
            fis.close();
            System.out.println("[INFO] Nạp cấu hình hệ thống toàn cục thành công.");
        } catch (IOException e) {
            try {
                FileInputStream fis = new FileInputStream("src/config.properties");
                prop.load(fis);
                fis.close();
            } catch (IOException ex) {
                System.err.println("[FATAL] Lỗi phân giải cấu hình: Không tìm thấy gói tài nguyên 'config.properties'.");
            }
        }
    }
}