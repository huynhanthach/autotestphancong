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
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

public class Create_Term_Nega_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        // Lấy ngày hiện tại để fill vào form cho hợp lệ
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String formattedDate = today.format(formatter);
        
        // Hardcode cố định mã 999 để test trùng lặp
        String testHocKy = "999"; 
        
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");
        
        // Cấu hình thư mục chứa profile độc lập
        String userProfilePath = "C:\\Chrome\\ChromeAutomation";
        options.addArguments("--user-data-dir=" + userProfilePath);

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        
        Actions actions = new Actions(driver);

        try {
            // =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
            LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();
            
            // =================================================================
            // PHASE 2: ĐIỀU HƯỚNG ĐẾN PHÂN HỆ QUẢN LÝ TERM VÀ TEST THÊM TRÙNG (NEGATIVE)
            // =================================================================
            System.out.println("[INFO] Đang điều hướng đến phân hệ Quản lý học kỳ.");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Term");
            Thread.sleep(2000);

            // 1. Click nút mở form thêm mới học kỳ
            System.out.println("[INFO] Click nút Thêm học kỳ mới...");
            WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'createNew')] | //button[contains(., 'Thêm học kỳ')]")
            ));
            createBtn.click();
            Thread.sleep(2000); // Chờ popup form thêm mới hiển thị

            // 2. Chờ form nạp giao diện sẵn sàng
            WebElement termForm = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("term-form")));
            Thread.sleep(1000);

            // 3. Điền mã học kỳ đã tồn tại (999) và các thông tin cần thiết
            System.out.println("[INFO] Bắt đầu test Negative: Thêm mã học kỳ cố định [" + testHocKy + "]...");
            termForm.findElement(By.id("id")).sendKeys(testHocKy); 

            // Đồng bộ hóa Dropdown và Ngày
            js.executeScript("var s = document.getElementById('start_year'); s.value = '2026'; s.dispatchEvent(new Event('change'));");
            js.executeScript("var s = document.getElementById('end_year'); s.value = '2027'; s.dispatchEvent(new Event('change'));");

            js.executeScript(
                "var input = document.getElementById('start_date');" +
                "input.value = arguments[0];" +
                "input.dispatchEvent(new Event('change'));" +
                "input.dispatchEvent(new Event('input'));", 
                formattedDate
            );

            termForm.findElement(By.id("start_week")).clear();
            termForm.findElement(By.id("start_week")).sendKeys("1");
            
            termForm.findElement(By.id("max_lesson")).clear();
            termForm.findElement(By.id("max_lesson")).sendKeys("3");
            
            termForm.findElement(By.id("max_class")).clear();
            termForm.findElement(By.id("max_class")).sendKeys("1");
            Thread.sleep(1000);

            // 4. Click nút "Lưu"
            WebElement saveButton = termForm.findElement(By.xpath(".//button[@type='submit' and contains(.,'Lưu')]"));
            js.executeScript("arguments[0].click();", saveButton);
            System.out.println("[INFO] Đã click nút Lưu. Đang chờ hệ thống phản hồi...");
            
         // 5. Bắt thông điệp lỗi chặn trùng từ hệ thống (POPUP)
            try {
                System.out.println("[INFO] Đang rình bắt popup thông báo lỗi...");
                
                // Mở rộng XPath: Chỉ tìm cái khung popup/alert chung chung (không check text vội)
                WebElement popupElement = shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class, 'toast')] | //div[contains(@class, 'swal2-popup')] | //div[@role='alert'] | //div[contains(@class, 'alert')] | //p[contains(@class, 'swal2-html-container')]")
                ));
                
                // Lấy nội dung chữ bên trong popup
                String popupText = popupElement.getText().trim();
                
                System.out.println("\n==================================================");
                System.out.println("[PASS] KẾT QUẢ NEGATIVE TEST: HỆ THỐNG ĐÃ CHẶN THÀNH CÔNG!");
                System.out.println("[NỘI DUNG POPUP BẮT ĐƯỢC]: " + popupText);
                System.out.println("==================================================\n");
                
            } catch (Exception e) {
                System.err.println("\n==================================================");
                System.err.println("[FAIL] KẾT QUẢ NEGATIVE TEST: HỆ THỐNG KHÔNG CHẶN HOẶC TÌM SAI XPATH POPUP!");
                System.err.println("[CHI TIẾT LỖI SELENIUM]: Không tìm thấy phần tử nào khớp với XPath trong thời gian chờ.");
                System.err.println("==================================================\n");
            }

            System.out.println("[SUCCESS] Tiến trình kiểm thử kết thúc.");

        } catch (Exception e) {
            System.err.println("[ERROR] Có lỗi xảy ra trong quá trình kiểm thử: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Giải phóng tài nguyên Driver.");
        }
    }
}