package User_Profile_Update_Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

/**
 * @className: User_Profile_Integration_Test
 * @description: Kịch bản kiểm thử tích hợp liên thông TR_BCNK_18 & TR_BCNK_19
 * Luồng: Cập nhật hồ sơ cá nhân -> Sang trang Quản lý người dùng -> Tìm kiếm -> Kiểm chứng xem tên mới đã đồng bộ chưa.
 */
public class User_Profile_Integration_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
    	 
    	final Properties prop = new Properties();

    	   
    	        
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

            // Mở menu User góc trên bên phải
            WebElement userMenuDropdown = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//a[contains(@class,'nav-link-user')] | //div[contains(@class,'user-nav')] | //span[contains(text(),'thach.')]/ancestor::a"
            )));
            userMenuDropdown.click();
            Thread.sleep(1000);

            // Vào mục "Hồ sơ"
            WebElement profileOption = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//a[contains(.,'Hồ sơ')] | //span[contains(text(),'Hồ sơ')]/ancestor::a"
            )));
            profileOption.click();
            System.out.println("[ACTION] Đã vào trang Hồ sơ cá nhân.");
            Thread.sleep(2500);

            // ------------------ THỰC HIỆN ĐỔI TÊN (TOGGLE) ------------------
            WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("full_name")));
            String currentName = nameInput.getAttribute("value").trim();
            String targetName;

            if (currentName.equalsIgnoreCase("Thạch")) {
                targetName = "ThạchJesus";
            } else {
                targetName = "Thạch";
            }

            System.out.println("[STATUS] Tên hiện tại: [" + currentName + "] -> Sẽ đổi thành: [" + targetName + "]");
            nameInput.clear();
            nameInput.sendKeys(targetName);
            Thread.sleep(1000);

            // Bấm nút Cập nhật
            WebElement updateBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//form[@id='profile-form']//button[@type='submit']"
            )));
            js.executeScript("arguments[0].click();", updateBtn);
            System.out.println("[SUCCESS] [TR_BCNK_18] Đã nhấn Cập nhật hồ sơ cá nhân.");
            Thread.sleep(3500); // Chờ hệ thống lưu hoàn tất

            // =================================================================
            // GIAI ĐOẠN 2: CHUYỂN SANG TRANG QUẢN LÝ NGƯỜI DÙNG ĐỂ KIỂM CHỨNG (TR_BCNK_19)
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH TÍCH HỢP: KIỂM TRA ĐỒNG BỘ TR_BCNK_19] =============");
            
            // Điều hướng thẳng tới trang Quản lý người dùng
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/User"); 
            Thread.sleep(3000); // Chờ bảng tải dữ liệu

         // Tìm chính xác ô Tìm kiếm dựa trên thuộc tính aria-controls="tblUser"
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[@type='search' and @aria-controls='tblUser']" +
                " | //input[@aria-controls='tblUser']" +
                " | //input[contains(@placeholder,'Nhập tìm kiếm...')]"
            )));
            
            searchField.clear();
            searchField.sendKeys(targetName); // Gõ tên mới (Thạch hoặc Thạch Jesus)
            System.out.println("[ACTION] Đang tìm kiếm người dùng với tên mới: [" + targetName + "]");
            Thread.sleep(2500); // Chờ bảng tblUser lọc dữ liệu

            // Lấy văn bản dòng đầu tiên của bảng kết quả
            WebElement firstRow = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//table//tbody//tr[1]"
            )));
            String firstRowText = firstRow.getText().trim();
            System.out.println("[DATA] Dòng dữ liệu tìm thấy trên bảng: " + firstRowText);

            // =================================================================
            // GIAI ĐOẠN 3: SO SÁNH THỰC TẾ (ASSERTION)
            // =================================================================
            if (firstRowText.contains(targetName)) {
                System.out.println("\n==================================================================");
                System.out.println("[PASS] KẾT QUẢ: Tên mới [" + targetName + "] đã được đồng bộ chính xác hiển thị tại Quản lý người dùng!");
                System.out.println("[TEST STATUS] TR_BCNK_18 & TR_BCNK_19: ĐẠT (PASSED) ✅");
                System.out.println("==================================================================\n");
            } else {
                System.err.println("\n==================================================================");
                System.err.println("[FAIL] KẾT QUẢ: Không tìm thấy tên mới [" + targetName + "] hiển thị trên bảng!");
                System.err.println("[TEST STATUS] TR_BCNK_18 & TR_BCNK_19: THẤT BẠI (FAILED) ❌");
                System.err.println("==================================================================\n");
            }

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Quá trình test bị lỗi đột ngột: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
            }
            System.out.println("[INFO] Đã giải phóng WebDriver.");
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
                System.err.println("[WARNING] Không tìm thấy config.properties.");
            }
        }
    }
}