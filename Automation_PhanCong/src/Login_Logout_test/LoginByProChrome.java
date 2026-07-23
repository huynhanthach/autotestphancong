package Login_Logout_test;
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

public class LoginByProChrome {
    private WebDriver driver;
    private WebDriverWait wait;

    // Constructor nhận vào driver từ class chính
    public LoginByProChrome(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    // Hàm thực thi luồng đăng nhập
    public void executeLogin() {
        System.out.println("[INFO] Kiểm tra trạng thái xác thực tại cổng đăng nhập...");
        driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");
        
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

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
    }
}
