package Term_Management_Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import Login_Logout_test.LoginByProChrome;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.Duration;
import java.util.Properties;

/**
 * Lớp kiểm thử đầu cuối (End-to-End Test):
 * Thêm mới học kỳ (Auto điền ngày hiện tại) -> Tìm kiếm -> Xóa học kỳ và xác nhận.
 */
public class Create_Search_Delete_Term_Test {

	private static final Properties prop = new Properties();
	

    public static void main(String[] args) {
    	LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String formattedDate = today.format(formatter);
        
        // Tạo mã học kỳ gồm đúng 3 số (Ví dụ lấy số năm hiện tại rút gọn + số ngẫu nhiên từ 1-9)
        String testHocKy = "3" + (int)(Math.random() * 90 + 10); // Tạo ra mã 3 chữ số ngẫu nhiên dạng 3xx
        // =================================================================
        // BƯỚC 1: KHỞI TẠO MÔI TRƯỜNG & THIẾT LẬP CHROME PROFILE
        // =================================================================
        loadConfig();
        
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");
        
        // Cấu hình thư mục chứa profile độc lập của trình duyệt để lưu session/cookie
        String userProfilePath = "C:\\Chrome\\ChromeAutomation";
        options.addArguments("--user-data-dir=" + userProfilePath);

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        
        // Khởi tạo bộ Actions toàn cục để điều hướng tọa độ chuột
        Actions actions = new Actions(driver);

        // Biến lưu trữ mã cấp bậc sẽ được kiểm thử xuyên suốt luồng (Mặc định ban đầu là 5554)
        String targetRankCode = "5554";

        try {
            /// =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();

            // =================================================================
            // PHASE 2: THÊM MỚI HỌC KỲ (CREATE TERM)
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Học kỳ.");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Term");

            // 1. Kích hoạt mở form thêm mới học kỳ
            WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'createNew')] | //button[contains(., 'Thêm học kỳ')]")
            ));
            createBtn.click();
            System.out.println("[INFO] Đã nhấp nút Thêm học kỳ.");

            // 2. Chờ form nạp giao diện sẵn sàng
            WebElement termForm = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("term-form")));
            Thread.sleep(1500);

            // 3. Nhập dữ liệu text & number vào form qua ID chuẩn xác từ HTML
            termForm.findElement(By.id("id")).sendKeys(testHocKy); 
            System.out.println("[INFO] Đã nhập Mã học kỳ kiểm thử: " + testHocKy);

            // 4. Đồng bộ hóa Dropdown Select2 bằng JavaScript
            js.executeScript("var s = document.getElementById('start_year'); s.value = '2026'; s.dispatchEvent(new Event('change'));");
            js.executeScript("var s = document.getElementById('end_year'); s.value = '2027'; s.dispatchEvent(new Event('change'));");

            // 🌟 XỬ LÝ CHỌN NGÀY BẮT ĐẦU: Ép thẳng chuỗi ngày hôm nay vào ô input ẩn của Flatpickr
            js.executeScript(
                "var input = document.getElementById('start_date');" +
                "input.value = arguments[0];" +
                "input.dispatchEvent(new Event('change'));" +
                "input.dispatchEvent(new Event('input'));", 
                formattedDate
            );
            System.out.println("[SUCCESS] Đã tự động chọn Ngày bắt đầu (Hôm nay): " + formattedDate);

            // Điền các trường số (Bám theo Touchspin)
            termForm.findElement(By.id("start_week")).clear();
            termForm.findElement(By.id("start_week")).sendKeys("1");
            
            termForm.findElement(By.id("max_lesson")).clear();
            termForm.findElement(By.id("max_lesson")).sendKeys("3");
            
            termForm.findElement(By.id("max_class")).clear();
            termForm.findElement(By.id("max_class")).sendKeys("1");

            Thread.sleep(1000);

            // 5. Submit lưu biểu mẫu thêm mới
            WebElement saveButton = termForm.findElement(By.xpath(".//button[@type='submit' and contains(.,'Lưu')]"));
            js.executeScript("arguments[0].click();", saveButton);
            System.out.println("[INFO] Đã gửi yêu cầu lưu form Thêm mới.");

            // 6. Xử lý đóng thông báo thành công nếu có alert bật lên
            try {
                WebElement confirmOkButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@class,'swal2-confirm')] | //button[contains(text(),'OK')]")
                ));
                confirmOkButton.click();
                System.out.println("[INFO] Đã đóng popup thông báo Tạo thành công.");
            } catch (Exception e) {}
            Thread.sleep(1000); // Chờ bảng tải lại danh sách bản ghi mới

            // =================================================================
            // PHASE 3: TÌM KIẾM HỌC KỲ VỪA TẠO (SEARCH TERM)
            // =================================================================
            System.out.println("[INFO] Tiến hành kiểm tra và tìm kiếm bản ghi vừa tạo.");
            
            WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@type='search' or contains(@placeholder, 'Tìm kiếm')]")
            ));
            searchInput.clear();
            searchInput.sendKeys(testHocKy); 
            System.out.println("[INFO] Đã gõ từ khóa '" + testHocKy + "' vào ô tìm kiếm.");
            Thread.sleep(3000); // Đợi bộ lọc Ajax DataTable thu hẹp dòng hiển thị

            // =================================================================
            // PHASE 4: XÓA HỌC KỲ VÀ XÁC NHẬN (DELETE & CONFIRM)
            // =================================================================
            System.out.println("[INFO] Kích hoạt tiến trình xóa bản ghi học kỳ.");

            // Định vị icon Thùng rác của bản ghi vừa search được
            WebElement deleteIcon = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//table//tbody//tr[contains(., '" + testHocKy + "')]//i[contains(@class,'feather-trash-2') or contains(@class,'delete')] | //table//tbody//tr[1]//a[contains(@class,'delete')]")
            ));
            js.executeScript("arguments[0].click();", deleteIcon);
            System.out.println("[SUCCESS] Đã nhấp chọn icon Xóa bản ghi.");
            Thread.sleep(2000);

            // Tự động tương tác SweetAlert xác nhận hành động: Bấm "Xóa" hoặc "Yes"
            try {
                WebElement confirmDeleteBtn = shortWait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@class,'swal2-confirm')] | //button[contains(.,'Xóa')] | //button[contains(.,'Yes')]")
                ));
                js.executeScript("arguments[0].click();", confirmDeleteBtn);
                System.out.println("[INFO] Đã bấm nút xác nhận đồng ý Xóa trên Popup cảnh báo.");
            } catch (Exception e) {
                try { driver.switchTo().alert().accept(); } catch (Exception ex) {}
            }

            // Chờ và xác minh Toast success thông báo hoàn thành từ hệ thống
            WebElement toastMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("toast-success")));
            System.out.println("[SUCCESS] Chu trình Test liên hoàn thành công! Kết quả: " + toastMessage.getText());
            Thread.sleep(3000);

        } catch (Exception e) {
            System.err.println("[ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã giải phóng WebDriver. Phiên chạy kết thúc.");
        }
    }

    private static void loadConfig() {
        try {
            FileInputStream fis = new FileInputStream("config.properties");
            prop.load(fis);
            fis.close();
        } catch (IOException e) {
            try {
                FileInputStream fis = new FileInputStream("src/config.properties");
                prop.load(fis);
                fis.close();
            } catch (IOException ex) {
                System.err.println("[ERROR] Không tìm thấy file config.properties.");
            }
        }
    }
}