package Timetable_Management_Test;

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

import Login_Logout_test.LoginByProChrome;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

/**
 * Kịch bản Kiểm thử Tự động (Negative Case): Phân công giảng dạy trùng lặp/không hợp lệ.
 * Luồng: Học kỳ 777 -> Ngành The Lampb Of God -> Lọc môn học -> Bật Popover Lớp 
 *        -> Gõ và chọn giảng viên "Jesus" -> Lưu -> Xác nhận hiển thị Pop-up thông báo trùng/đã phân công.
 */
public class Lecture_Assignment_Negative_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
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
        
        try {
        	// =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();
            // Điều hướng sang phân hệ Phân công giảng dạy
            System.out.println("[INFO] Điều hướng tới phân hệ Phân công giảng dạy...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Timetable/Assign"); 
            Thread.sleep(2000);

            // =================================================================
            // GIAI ĐOẠN 2: THIẾT LẬP BỘ LỌC HỌC KỲ VÀ NGÀNH
            // =================================================================
            // 2.1 Chọn học kỳ 777
            WebElement termContainer = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@id,'select2-term-container')]/ancestor::span[contains(@class,'select2')] | //label[contains(.,'Học kỳ')]/..//span[contains(@class,'select2')]")
            ));
            termContainer.click();
            Thread.sleep(1000);

            WebElement termSearchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("select2-search__field")));
            termSearchField.sendKeys("777");
            Thread.sleep(1000);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//ul[contains(@id,'results')]//li[text()='777' or contains(.,'777')]"))).click();
            System.out.println("[SUCCESS] Đã chọn Học kỳ: 777.");

            // 2.2 Chọn ngành The Lampb Of God
            WebElement majorContainer = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@id,'select2-major-container')]/ancestor::span[contains(@class,'select2')] | //label[contains(.,'Ngành')]/..//span[contains(@class,'select2')]")
            ));
            majorContainer.click();
            Thread.sleep(3000);

            WebElement majorSearchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("select2-search__field")));
            majorSearchField.sendKeys("The Lampb Of God");
            Thread.sleep(3000);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//ul[contains(@id,'results')]//li[contains(text(),'The Lampb Of God')]"))).click();
            System.out.println("[SUCCESS] Đã chọn Ngành: The Lampb Of God.");
            Thread.sleep(4000);

            // =================================================================
            // GIAI ĐOẠN 3: LỌC MÔN HỌC
            // =================================================================
            WebElement subjectDropdownBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@placeholder='Lọc môn học']/ancestor::div[contains(@class,'select2')] | //ul[contains(@class,'select2-selection__rendered') and .//input[@placeholder='Lọc môn học']]")
            ));
            subjectDropdownBtn.click();
            Thread.sleep(1000);

            WebElement deselectAllBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Bỏ chọn tất cả')] | //*[contains(text(),'Bỏ chọn tất cả')]")
            ));
            deselectAllBtn.click();
            Thread.sleep(1000);

            WebElement subjectSearchField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Lọc môn học' or @class='select2-search__field']")
            ));
            subjectSearchField.sendKeys("Nhập môn Công nghệ thông tin");
            Thread.sleep(1000);

            WebElement targetSubjectOpt = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'subjectFilter-results')]//li[contains(.,'Nhập môn Công nghệ thông tin')] | //li[contains(text(),'Nhập môn Công nghệ thông tin')]")
            ));
            targetSubjectOpt.click();
            subjectSearchField.sendKeys(Keys.ESCAPE);
            Thread.sleep(3000);

            // =================================================================
            // GIAI ĐOẠN 4: THỰC HIỆN PHÂN CÔNG GIẢNG VIÊN "JESUS" (LUỒNG TIÊU CỰC)
            // =================================================================
            System.out.println("[INFO] Đang mở ô phân công...");
            WebElement targetClass = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//tr[@id='71ITBS10103-777-25203']//button[contains(@class,'btn')]"
            )));

            String dynamicClassId = targetClass.getAttribute("id") != null ? targetClass.getAttribute("id").trim() : "71ITBS10103-777-25203";

            org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(driver);
            actions.moveToElement(targetClass).perform();
            Thread.sleep(1500);

            //Click 3 lần tranh bug vang ô thật nhẹ bằng lệnh click tiêu chuẩn của Selenium (Không dùng JS Click ngầm)
            System.out.println("[INFO] Click vào ô chưa phân công...");
            targetClass.click();
            Thread.sleep(1500);
            targetClass.click();
            Thread.sleep(1500);
            targetClass.click();
            
            // Chờ Popover hiển thị
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".popover.show")));

            // Mở dropdown chọn Giảng viên
            WebElement lecturerDropdown = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//div[contains(@class,'popover') and contains(@class,'show')]//span[contains(@class,'select2-selection--single')]"
            )));
            actions.moveToElement(lecturerDropdown).click().perform();
            Thread.sleep(1500);

            // Tìm kiếm và chọn giảng viên "Jesus"
            System.out.println("[INFO] Nhập tên Giảng viên: Jesus...");
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//span[contains(@class,'select2-container--open')]//input[@class='select2-search__field']"
            )));
            searchField.sendKeys("Jesus");
            Thread.sleep(2000); 

            WebElement jesusOption = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//ul[contains(@id,'results')]//li[contains(text(),'Jesus') or text()='Jesus']"
            )));
            jesusOption.click();
            Thread.sleep(1000);

            // Bấm nút tích xanh để xác nhận lưu phân công
            
            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//div[contains(@class,'popover') and contains(@class,'show')]//button[contains(@class,'btn-assign') and @data-id='" + dynamicClassId + "']"
            )));
            actions.moveToElement(saveBtn).click().perform();

            Thread.sleep(2000);
            // =================================================================
            // GIAI ĐOẠN 5: KIỂM TRA POPUP THÔNG BÁO LỖI / ĐÃ PHÂN CÔNG
            // =================================================================
            System.out.println("[WAIT] Đang chờ Pop-up phản hồi về việc trùng/đã phân công...");

            // Bắt Pop-up cảnh báo (Thường sử dụng Toastr, SweetAlert hoặc Alert Bootstrap)
            WebElement popUpMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//div[contains(@class,'toast') or contains(@class,'swal2-popup') or contains(@class,'alert') or contains(text(),'đã') or contains(text(),'trùng')]"
            )));

            String alertText = popUpMessage.getText().trim();
            System.out.println("[NEGATIVE TEST RESULT] Nội dung Pop-up phản hồi: \"" + alertText + "\"");

            if (alertText.toLowerCase().contains("đã") || alertText.toLowerCase().contains("trùng") || alertText.toLowerCase().contains("lỗi")) {
                System.out.println("[PASSED] Kiểm thử tiêu cực thành công: Hệ thống chặn và hiển thị thông báo chính xác.");
            } else {
                System.out.println("[WARNING] Pop-up xuất hiện nhưng nội dung cần xem xét lại: " + alertText);
            }

        } catch (Exception e) {
            System.err.println("[TEST FAILED] Có lỗi xảy ra trong quá trình thực thi: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã giải phóng tài nguyên WebDriver. Hoàn thành kiểm thử.");
        }
    }

    private static void loadConfig() {
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            prop.load(fis);
            System.out.println("[INFO] Nạp cấu hình hệ thống toàn cục thành công.");
        } catch (IOException e) {
            try (FileInputStream fis = new FileInputStream("src/config.properties")) {
                prop.load(fis);
            } catch (IOException ex) {
                System.err.println("[FATAL] Lỗi cấu hình: File 'config.properties' không tồn tại.");
            }
        }
    }
}