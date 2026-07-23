package User_Management_Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Properties;

public class Delete_User_Constraint_NegativeTest {

	 private static final Properties prop = new Properties();

	    public static void main(String[] args) {
	        
	        // =================================================================
	        // BƯỚC 1: KHỞI TẠO MÔI TRƯỜNG & THIẾT LẬP CHROME PROFILE
	        // =================================================================
	        
	        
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
	            // =================================================================
	            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
	            // =================================================================
	            System.out.println("[INFO] Kiểm tra trạng thái xác thực tại cổng đăng nhập...");
	            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");
	            Thread.sleep(3000); 

	            // Kiểm tra nếu hệ thống chưa lưu phiên (vẫn dừng ở trang Login)
	            if (driver.getCurrentUrl().contains("Login")) {
	                System.out.println("[WARNING] Phiên làm việc trống hoặc đã hết hạn. Khởi chạy tiến trình đăng nhập...");
	                
	                // Click nút Đăng nhập màu cam
	                WebElement orangeLoginBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
	                    "//button[contains(.,'Đăng nhập')] | //a[contains(.,'Đăng nhập')] | //*[contains(@class,'btn') and contains(text(),'Đăng nhập')]"
	                )));
	                orangeLoginBtn.click();
	                System.out.println("[SUCCESS] Đã click nút Đăng nhập màu cam. Chuyển tiếp tới trang Microsoft...");

	                // Chờ hệ thống đăng nhập thành công và đẩy về trang chủ của hệ thống
	                wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("login")));
	                System.out.println("[SUCCESS] Đăng nhập và tạo Session thành công.");
	            } else {
	                System.out.println("[SUCCESS] Trình duyệt đã nhận diện Session hoạt động. Bỏ qua bước đăng nhập.");
	            }
	            
	         // ================================================================
	            // PHASE 2: ĐIỀU HƯỚNG ĐẾN PHÂN HỆ QUẢN LÝ NGƯỜI DÙNG
	            // ================================================================
	            System.out.println("[INFO] Đang điều hướng đến phân hệ Quản lý người dùng.");

	            // Truy cập trực tiếp trang danh sách người dùng.
	            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/User");

            // 2. Tìm kiếm 
            System.out.println("[INFO] Đang tìm kiếm 1502045699906");
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@type='search' or contains(@class,'form-control-sm') or @placeholder='Nhập tìm kiếm...']")
            ));
            searchField.clear();
            searchField.sendKeys("1502045699906");
            searchField.sendKeys(Keys.ENTER);
            Thread.sleep(3000); // Chờ bảng dữ liệu lọc ra dòng 999
            
            // 3. Click vào nút xóa màu đỏ của 
            System.out.println("[INFO] Click nút xóa 1502045699906");
            WebElement deleteBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//table//tbody/tr[contains(.,'1502045699906')]//a[contains(@class,'btn-outline-danger')] | //table//tbody/tr[contains(.,'1502045699906')]//i[contains(@class,'trash')]")
            ));
            deleteBtn.click();
            Thread.sleep(3000); 
            // 4. Xác nhận đồng ý xóa trên Popup thứ nhất ("Bạn có chắc muốn xoá học kỳ này?")
            System.out.println("[INFO] Đang xác nhận xóa trên popup cảnh báo đầu tiên...");
            WebElement confirmDeleteBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'confirm') and text()='Xoá'] | //button[contains(text(),'Xoá')]")
            ));
            confirmDeleteBtn.click();
            Thread.sleep(5000); // Chờ popup thông báo lỗi xuất hiện

            // 5. Bắt lấy thông điệp chặn xóa từ hệ thống và in ra màn hình Console
            WebElement errorMsgElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class,'showSweetAlert')]//p | //div[contains(@class,'swal2-html-container')] | //*[contains(text(),'Không thể xoá do học kỳ này đã có dữ liệu!')]")
            ));
            String errorMessage = errorMsgElement.getText().trim();
            System.out.println("\n==================================================");
            System.out.println("[HỆ THỐNG PHẢN HỒI]: " + errorMessage);
            System.out.println("==================================================\n");
            Thread.sleep(3000); 
            // 6. Click nút "OK" trên popup thông báo lỗi để hoàn tất kịch bản test an toàn
            WebElement okBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'confirm') and text()='OK'] | //button[text()='OK']")
            ));
            okBtn.click();
            System.out.println("[SUCCESS] Đã click OK đóng popup cảnh báo thành công. Luồng test Negative hoạt động đúng kỳ vọng.");
            Thread.sleep(2000);

        } catch (Exception e) {
            System.err.println("[ERROR] Có lỗi xảy ra trong quá trình kiểm thử: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Giải phóng tài nguyên Driver.");
        }
    }
}