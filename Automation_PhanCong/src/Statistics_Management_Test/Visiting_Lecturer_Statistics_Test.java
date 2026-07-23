package Statistics_Management_Test;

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
import java.util.List;
import java.util.Properties;

/**
 * Kịch bản Kiểm thử Tự động: Đăng nhập -> Thống kê giảng viên thỉnh giảng 
 * -> Tra cứu học kỳ 777 (Gõ, Enter đóng form) -> Bấm Thống kê (JS Click) -> In dữ liệu bảng biểu.
 */
public class Visiting_Lecturer_Statistics_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        // =================================================================
        // BƯỚC 1: KHỞI TẠO & CẤU HÌNH MÔI TRƯỜNG
        // =================================================================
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
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();


            // =================================================================
            // GIAI ĐOẠN 2: ĐIỀU HƯỚNG URL & THỰC THI BỘ LỌC THỐNG KÊ
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Thống kê giảng viên thỉnh giảng...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Statistics/VisitingLecturer"); 
            Thread.sleep(2000);

            // 2.1 Kích hoạt dropdown Học kỳ
            WebElement termDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@id,'select2-term-container') or contains(@id,'select2-hocky')]/ancestor::span[contains(@class,'select2')] | //label[contains(.,'Học kỳ')]/..//span[contains(@class,'select2')]")
            ));
            termDropdown.click();
            Thread.sleep(1000);

            // Định vị ô tìm kiếm Select2 đang active
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("select2-search__field")));
            
            // Gõ giá trị "777" và truyền phím ENTER để đóng form Select2
            searchField.sendKeys("777");
            Thread.sleep(1000);
            searchField.sendKeys(Keys.ENTER); 
            System.out.println("[SUCCESS] Đã nhập '777' và nhấn ENTER để chọn học kỳ.");
            
            // Chờ 1.5 giây để hiệu ứng đóng form của Select2 biến mất hoàn toàn khỏi DOM hiển thị
            Thread.sleep(1500); 

            // 2.2 BẢN VÁ LỖI: Định vị nút "Thống kê" và thực hiện click bằng JavaScript
            WebElement statisticsButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//button[contains(.,'Thống kê')] | //button[contains(@class,'btn-primary') and contains(.,'Thống kê')]")
            ));
            
            // Click thông qua JavaScript để bỏ qua lỗi tranh chấp tiêu điểm (Focus Interception)
            js.executeScript("arguments[0].click();", statisticsButton);
            System.out.println("[INFO] Đã bấm nút 'Thống kê' bằng JavaScript thành công.");
            
            // Chờ 3.5 giây để dữ liệu bảng Ajax nạp xong dữ liệu mới
            Thread.sleep(3500);

            // =================================================================
            // GIAI ĐOẠN 3: TRÍCH XUẤT VÀ IN DỮ LIỆU BẢNG BIỂU
            // =================================================================
            System.out.println("\n============= DANH SÁCH GIẢNG VIÊN THỈNH GIẢNG =============");
            
            List<WebElement> tableRows = driver.findElements(By.xpath("//table[contains(@class,'table')]//tbody//tr"));
            
            if (tableRows.isEmpty() || (tableRows.size() == 1 && (tableRows.get(0).getText().contains("No data") || tableRows.get(0).getText().isEmpty()))) {
                System.out.println("[INFO] Bảng thống kê hiện tại trống hoặc học kỳ này chưa có giảng viên thỉnh giảng.");
            } else {
                System.out.println("Tìm thấy tổng cộng " + tableRows.size() + " hàng bản ghi dữ liệu.");
                System.out.println("------------------------------------------------------------");
                
                int printedRows = 0;
                for (WebElement row : tableRows) {
                    String rowText = row.getText().trim();
                    if (!rowText.isEmpty() && printedRows < 10) {
                        System.out.println("Hàng #" + (printedRows + 1) + ": " + rowText.replace("\n", " | "));
                        printedRows++;
                    }
                }
            }
            System.out.println("============================================================\n");

            Thread.sleep(2000);
            System.out.println("[SUCCESS] Kịch bản kiểm thử Thống kê giảng viên thỉnh giảng hoàn thành tốt đẹp.");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản kiểm thử gặp lỗi: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã giải phóng tài nguyên WebDriver.");
        }
    }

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
                System.err.println("[FATAL] Lỗi phân giải cấu hình: Tập tin 'config.properties' không tồn tại.");
            }
        }
    }
}