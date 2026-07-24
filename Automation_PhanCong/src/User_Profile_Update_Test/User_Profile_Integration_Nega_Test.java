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
 * @className: User_Profile_Integration_Nega_Test
 * @description: Kịch bản kiểm thử tích hợp liên thông TR_BCNK_18 & TR_BCNK_19 kết hợp Negative Test
 */
public class User_Profile_Integration_Nega_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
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
        
        Actions actions = new Actions(driver);
        String targetName = "ThạchJesus";

        try {
            // =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
            System.out.println("[INFO] Kiểm tra trạng thái xác thực tại cổng đăng nhập...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");
            Thread.sleep(3000); 

            if (driver.getCurrentUrl().contains("Login")) {
                System.out.println("[WARNING] Phiên làm việc trống hoặc đã hết hạn. Khởi chạy tiến trình đăng nhập...");
                
                WebElement orangeLoginBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                    "//button[contains(.,'Đăng nhập')] | //a[contains(.,'Đăng nhập')] | //*[contains(@class,'btn') and contains(text(),'Đăng nhập')]"
                )));
                orangeLoginBtn.click();
                System.out.println("[SUCCESS] Đã click nút Đăng nhập màu cam. Chuyển tiếp tới trang Microsoft...");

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

            // ------------------ NHẬP CỐ ĐỊNH TÊN "ThạchJesus" ------------------
            WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("full_name")));
            System.out.println("[STATUS] Sẽ đổi tên thành: [" + targetName + "]");
            nameInput.clear();
            nameInput.sendKeys(targetName);
            Thread.sleep(1000);

            WebElement updateBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//form[@id='profile-form']//button[@type='submit']"
            )));
            js.executeScript("arguments[0].click();", updateBtn);
            System.out.println("[SUCCESS] [TR_BCNK_18] Đã nhấn Cập nhật hồ sơ cá nhân với tên mới.");
            Thread.sleep(3500); 

            // =================================================================
            // GIAI ĐOẠN 2: NEGATIVE TEST - ĐỂ TRỐNG VÀ KIỂM TRA NỘI DUNG POPUP LỖI
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH NEGATIVE TEST: ĐỂ TRỐNG HỌ TÊN] =============");

            // 1. Điều hướng lại về trang Hồ sơ cá nhân
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Update");
            Thread.sleep(2500);

            // 2. Xóa trắng ô họ tên
            WebElement nameInputNegative = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("full_name")));
            nameInputNegative.clear();
            System.out.println("[ACTION] Đã xóa trắng ô họ tên.");
            Thread.sleep(1000);

            // 3. Bấm nút Cập nhật khi dữ liệu đang trống
            WebElement updateBtnNegative = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//form[@id='profile-form']//button[@type='submit']"
            )));
            js.executeScript("arguments[0].click();", updateBtnNegative);
            System.out.println("[ACTION] Đã nhấn Cập nhật khi dữ liệu đang trống.");
            Thread.sleep(2000);

            // 4. Kiểm tra và trích xuất nội dung popup/thông báo lỗi của hệ thống
            try {
                WebElement popupMessage = shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class, 'toast') or contains(@class, 'alert') or contains(@class, 'invalid-feedback') or @role='alert']")
                ));
                String popupText = popupMessage.getText().trim();
                System.out.println("[INFO] Phát hiện popup/thông báo từ hệ thống với nội dung: [" + popupText + "]");
                
                if (!popupText.isEmpty()) {
                    System.out.println("[PASS] NEGATIVE TEST ĐẠT: Hệ thống hiển thị popup cảnh báo khi để trống dữ liệu.");
                } else {
                    System.err.println("[WARNING] Popup hiển thị nhưng không có nội dung chữ.");
                }
            } catch (Exception e) {
                System.err.println("[BUG DETECTED] NEGATIVE TEST THẤT BẠI: Không tìm thấy popup thông báo lỗi nào xuất hiện khi để trống dữ liệu! (Hệ thống cho phép gửi dữ liệu trống)");
            }

            // =================================================================
            // GIAI ĐOẠN 3: CHUYỂN SANG TRANG QUẢN LÝ NGƯỜI DÙNG ĐỂ KIỂM CHỨNG (TR_BCNK_19)
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH TÍCH HỢP: KIỂM TRA ĐỒNG BỘ TR_BCNK_19] =============");
            
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/User"); 
            Thread.sleep(3000); 

            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[@type='search' and @aria-controls='tblUser']" +
                " | //input[@aria-controls='tblUser']" +
                " | //input[contains(@placeholder,'Nhập tìm kiếm...')]"
            )));
            
            searchField.clear();
            searchField.sendKeys(targetName); 
            System.out.println("[ACTION] Đang tìm kiếm người dùng với tên cố định: [" + targetName + "]");
            Thread.sleep(2500); 

            WebElement firstRow = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//table//tbody//tr[1]"
            )));
            String firstRowText = firstRow.getText().trim();
            System.out.println("[DATA] Dòng dữ liệu tìm thấy trên bảng: " + firstRowText);

            // =================================================================
            // GIAI ĐOẠN 4: SO SÁNH THỰC TẾ (ASSERTION)
            // =================================================================
            // Vì ở bước trước ta để trống và hệ thống hông chan (cho lưu rỗng),
            // nên tên trước đó ("ThạchJesus") hong được giữ trên hệ thống.
            if (firstRowText.contains(targetName)) {
                System.out.println("\n==================================================================");
                System.out.println("[PASS] KẾT QUẢ: Dữ liệu được bảo lưu thành công! Tên cũ [" + targetName + "] vẫn hiển thị chính xác tại Quản lý người dùng do hệ thống đã chặn hành vi để trống.");
                System.out.println("[TEST STATUS] TR_BCNK_18 & TR_BCNK_19 (Negative Validation): ĐẠT (PASSED) ✅");
                System.out.println("==================================================================\n");
            } else {
                System.err.println("\n==================================================================");
                System.err.println("[FAIL] KẾT QUẢ: Dữ liệu lưu rỗng! Không tìm thấy [" + targetName + "] trên bảng.");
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