package Remuneration_Management_Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import Login_Logout_test.LoginByProChrome;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

/**
 * @className: Create_Academic_Degree_Negative_Test
 * @description: Kịch bản kiểm thử Negative Thêm Học hàm, học vị
 * 1. Trùng mã 777 (Popup cảnh báo đã tồn tại).
 * 2. Nhập mã 777, bỏ trống tên (Không lưu được).
 * 3. Bỏ trống mã, nhập tên (Không lưu được).
 */
public class Create_Academic_Degree_Negative_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        loadConfig();

        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");
        
        String userProfilePath = "C:\\Chrome\\ChromeAutomation";
        options.addArguments("--user-data-dir=" + userProfilePath);

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            // =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC
            // =================================================================
            LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();

            // =================================================================
            // GIAI ĐOẠN 2: CHUYỂN HƯỚNG SANG PHÂN HỆ ACADEMIC DEGREE
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Học hàm, học vị...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/AcademicDegree");
            Thread.sleep(3000); 

            // =================================================================
            // GIAI ĐOẠN 3: NEGATIVE TEST 1 - TRÙNG MÃ (777 - Jesus The Lamp Of God)
            // =================================================================
            System.out.println("\n============= [NEGATIVE TEST 1: TRÙNG MÃ DỮ LIỆU] =============");
            WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(.,'Thêm HH, HV mới')] | //*[contains(text(),'Thêm HH, HV mới')]"
            )));
            addBtn.click();
            Thread.sleep(1500); 

            WebElement codeInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("id")));
            WebElement nameInput = driver.findElement(By.id("name"));
            WebElement saveModalBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//button[contains(.,'Lưu')] | //button[@type='submit' and contains(.,'Lưu')] | //div[contains(@class,'modal-footer')]//button[contains(text(),'Lưu')]"
            )));

            codeInput.sendKeys("777");
            nameInput.sendKeys("Jesus The Lamp Of God");
            System.out.println("[ACTION] Đã nhập Mã [777] - Tên [Jesus The Lamp Of God]");
            
            js.executeScript("arguments[0].click();", saveModalBtn);
            
            try {
                WebElement errorMsgElement = shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'swal2-popup') or contains(@class,'toast') or contains(@class,'alert')]//descendant-or-self::*[contains(text(),'tồn tại') or contains(text(),'lỗi') or contains(text(),'không thành công')]")
                ));
                System.out.println("[PASS] KẾT QUẢ TEST 1: Hệ thống chặn thành công với thông báo: " + errorMsgElement.getText().trim());
                
                // Đóng popup lỗi (nếu có nút OK) hoặc tải lại trang để làm sạch form
                try {
                    WebElement okBtn = driver.findElement(By.xpath("//button[contains(@class,'swal2-confirm') or text()='OK']"));
                    okBtn.click();
                } catch (Exception ignored) {}
                
            } catch (Exception e) {
                System.err.println("[FAIL] KẾT QUẢ TEST 1: Không bắt được popup thông báo lỗi trùng mã.");
            }

            // =================================================================
            // GIAI ĐOẠN 4: NEGATIVE TEST 2 - CÓ MÃ (777), BỎ TRỐNG TÊN
            // =================================================================
            System.out.println("\n============= [NEGATIVE TEST 2: BỎ TRỐNG TÊN] =============");
            driver.navigate().refresh(); // Refresh để đảm bảo form sạch sẽ
            Thread.sleep(3000);
            
            addBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(.,'Thêm HH, HV mới')] | //*[contains(text(),'Thêm HH, HV mới')]")));
            addBtn.click();
            Thread.sleep(1500);
            
            codeInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("id")));
            nameInput = driver.findElement(By.id("name"));
            saveModalBtn = driver.findElement(By.xpath("//button[contains(.,'Lưu')] | //button[@type='submit' and contains(.,'Lưu')]"));

            codeInput.sendKeys("777");
            nameInput.clear(); // Để trống tên
            System.out.println("[ACTION] Đã nhập Mã [777] - Tên [Để trống]");
            
            js.executeScript("arguments[0].click();", saveModalBtn);
            Thread.sleep(1500);

            // Kiểm tra form vẫn còn mở (tức là không lưu được) hoặc xuất hiện html5 validation
            if (codeInput.isDisplayed()) {
                System.out.println("[PASS] KẾT QUẢ TEST 2: Form không đóng, không thể lưu khi bỏ trống Tên.");
            } else {
                System.err.println("[FAIL] KẾT QUẢ TEST 2: Lỗi hệ thống, có thể lưu thành công dù để trống Tên.");
            }

            // =================================================================
            // GIAI ĐOẠN 5: NEGATIVE TEST 3 - BỎ TRỐNG MÃ, CÓ NHẬP TÊN
            // =================================================================
            System.out.println("\n============= [NEGATIVE TEST 3: BỎ TRỐNG MÃ] =============");
            driver.navigate().refresh(); 
            Thread.sleep(3000);
            
            addBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(.,'Thêm HH, HV mới')] | //*[contains(text(),'Thêm HH, HV mới')]")));
            addBtn.click();
            Thread.sleep(1500);
            
            codeInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("id")));
            nameInput = driver.findElement(By.id("name"));
            saveModalBtn = driver.findElement(By.xpath("//button[contains(.,'Lưu')] | //button[@type='submit' and contains(.,'Lưu')]"));

            codeInput.clear(); // Để trống mã
            nameInput.sendKeys("Jesus The Lamp Of God");
            System.out.println("[ACTION] Đã nhập Mã [Để trống] - Tên [Jesus The Lamp Of God]");
            
            js.executeScript("arguments[0].click();", saveModalBtn);
            Thread.sleep(1500);

            // Kiểm tra form vẫn còn mở (tức là không lưu được)
            if (nameInput.isDisplayed()) {
                System.out.println("[PASS] KẾT QUẢ TEST 3: Form không đóng, không thể lưu khi bỏ trống Mã.");
            } else {
                System.err.println("[FAIL] KẾT QUẢ TEST 3: Lỗi hệ thống, có thể lưu thành công dù để trống Mã.");
            }

            System.out.println("\n[SUCCESS] Hoàn tất toàn bộ kịch bản Negative Test.");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Quá trình test bị gián đoạn: " + e.getMessage());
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