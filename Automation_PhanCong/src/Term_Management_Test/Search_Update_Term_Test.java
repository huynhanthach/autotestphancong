package Term_Management_Test;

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
import java.time.Duration;
import java.util.Properties;

/**
 * Lớp kiểm thử tự động chức năng Tìm kiếm và Cập nhật Học kỳ (Search & Update Term)
 * tích hợp bộ xử lý logic biên (Boundary Logic) tăng/giảm giá trị động cho toàn bộ các trường.
 */
public class Search_Update_Term_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        // 1. Nạp cấu hình tài khoản
        loadConfig();
        String username = prop.getProperty("VLU_USERNAME").trim(); 
        String password = prop.getProperty("VLU_PASSWORD").trim();  
        
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            // =================================================================
            // PHASE 1: ĐĂNG NHẬP HỆ THỐNG
            // =================================================================
            System.out.println("[INFO] Khởi động tiến trình kiểm thử tính năng Đăng nhập.");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");

            WebElement vluLoginButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, 'Challenge')] | //button[contains(., 'Văn Lang')] | //a[contains(., 'Đăng nhập')] | //button[@type='submit']")
            ));
            vluLoginButton.click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("i0116"))).sendKeys(username);
            wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))).click();
            Thread.sleep(2000); 

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("i0118"))).sendKeys(password);
            wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))).click();

            System.out.println("[WAIT] Hệ thống đang đợi xác thực MFA...");
            Thread.sleep(20000); 

            try { shortWait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))).click(); } catch (Exception e) {}
            try {
                shortWait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(),'Đăng nhập')] | //button[contains(text(),'Đăng nhập')] | //a[contains(@href,'Login')]"))).click();
            } catch (Exception e) {}

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[contains(text(),'thach.')] | //*[contains(@class,'user-name')] | //a[contains(@class,'nav-link')]//span")));
            System.out.println("[SUCCESS] Đăng nhập thành công.");
            Thread.sleep(2000); 

            // =================================================================
            // PHASE 2: ĐIỀU HƯỚNG VÀ TÌM KIẾM HỌC KỲ "777"
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Học kỳ.");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Term");
            
            WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@type='search' or contains(@placeholder, 'Tìm kiếm')]")
            ));
            searchInput.clear();
            searchInput.sendKeys("777");
            Thread.sleep(2000); 

            WebElement editButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//table[contains(@class, 'table')]//tbody//tr[contains(., '777')]//a[contains(@class, 'edit')] | //table[contains(@class, 'table')]//tbody//tr[contains(., '777')]//*[contains(@class, 'fa-edit')]/..")
            ));
            editButton.click();
            System.out.println("[INFO] Đã mở Form chỉnh sửa học kỳ 777.");

            // Chờ biểu mẫu nạp xong dữ liệu công khai trên màn hình
            WebElement termForm = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("term-form")));
            Thread.sleep(1500);

            // =================================================================
            // PHASE 3: XỬ LÝ LOGIC ĐỘNG DỰA TRÊN NGƯỠNG BIÊN (MIN / MAX)
            // =================================================================
            System.out.println("[INFO] Thực hiện tính toán logic tăng giảm giá trị động.");

            // 1. XỬ LÝ NĂM BẮT ĐẦU (Min: 2017 | Max: 2037)
            WebElement startYearContainer = termForm.findElement(By.id("select2-start_year-container"));
            int currentStartYear = Integer.parseInt(startYearContainer.getText().trim());
            int newStartYear = (currentStartYear == 2037) ? currentStartYear - 1 : currentStartYear + 1;
            js.executeScript("var s = document.getElementById('start_year'); s.value = arguments[0]; s.dispatchEvent(new Event('change'));", String.valueOf(newStartYear));
            System.out.println("[UPDATE] Năm bắt đầu: " + currentStartYear + " -> " + newStartYear);

            // 2. XỬ LÝ NĂM KẾT THÚC (Min: 2020 | Max: 2040)
            WebElement endYearContainer = termForm.findElement(By.id("select2-end_year-container"));
            int currentEndYear = Integer.parseInt(endYearContainer.getText().trim());
            int newEndYear = (currentEndYear == 2040) ? currentEndYear - 1 : currentEndYear + 1;
            js.executeScript("var s = document.getElementById('end_year'); s.value = arguments[0]; s.dispatchEvent(new Event('change'));", String.valueOf(newEndYear));
            System.out.println("[UPDATE] Năm kết thúc: " + currentEndYear + " -> " + newEndYear);

            // 3. XỬ LÝ TUẦN BẮT ĐẦU (Min: 1 | Max: 52)
            WebElement startWeekInput = termForm.findElement(By.id("start_week"));
            int currentWeek = Integer.parseInt(startWeekInput.getAttribute("value").trim());
            int newWeek = (currentWeek == 52) ? currentWeek - 1 : (currentWeek == 1) ? currentWeek + 1 : currentWeek + 1;
            startWeekInput.clear();
            startWeekInput.sendKeys(String.valueOf(newWeek));
            System.out.println("[UPDATE] Tuần bắt đầu: " + currentWeek + " -> " + newWeek);

            // 4. XỬ LÝ TIẾT TỐI ĐA (Min: 1 | Max: 15)
            WebElement maxLessonInput = termForm.findElement(By.id("max_lesson"));
            int currentLesson = Integer.parseInt(maxLessonInput.getAttribute("value").trim());
            int newLesson = (currentLesson == 15) ? currentLesson - 1 : (currentLesson == 1) ? currentLesson + 1 : currentLesson + 1;
            maxLessonInput.clear();
            maxLessonInput.sendKeys(String.valueOf(newLesson));
            System.out.println("[UPDATE] Tiết tối đa: " + currentLesson + " -> " + newLesson);

            // 5. XỬ LÝ LỚP TỐI ĐA (Min: 1 | Max: 100)
            WebElement maxClassInput = termForm.findElement(By.id("max_class"));
            int currentClass = Integer.parseInt(maxClassInput.getAttribute("value").trim());
            int newClass = (currentClass == 30) ? currentClass - 1 : (currentClass == 1) ? currentClass + 1 : currentClass + 1;
            maxClassInput.clear();
            maxClassInput.sendKeys(String.valueOf(newClass));
            System.out.println("[UPDATE] Lớp tối đa: " + currentClass + " -> " + newClass);

            Thread.sleep(2000); 

            // =================================================================
            // PHASE 4: LƯU VÀ HOÀN TẤT KIỂM THỬ
            // =================================================================
            WebElement saveButton = termForm.findElement(By.xpath(".//button[@type='submit' and contains(.,'Lưu')]"));
            js.executeScript("arguments[0].click();", saveButton);
            System.out.println("[INFO] Đã nhấn nút Lưu thay đổi dữ liệu học kỳ.");

            // Chờ phản hồi toast báo thành công từ hệ thống
            WebElement toastMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("toast-success")));
            System.out.println("[SUCCESS] Kịch bản hoàn tất! Hệ thống báo: " + toastMessage.getText());
            Thread.sleep(3000);

        } catch (Exception e) {
            System.err.println("[ERROR] Có lỗi xảy ra: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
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
                System.err.println("[ERROR] Không tìm thấy file config.properties.");
            }
        }
    }
}