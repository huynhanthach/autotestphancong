package Remuneration_Management_Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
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
 * @className: Subject_Language_Toggle_Test
 * @description: Kịch bản kiểm thử tự động đảo trạng thái ngôn ngữ môn học:
 * - Nếu đang tick Tiếng Việt -> Bỏ chọn (untick)
 * - Nếu đang là Tiếng Anh (chưa tick Tiếng Việt) -> Chọn Tiếng Việt (tick)
 */
public class Subject_Language_Toggle_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        // =================================================================
        // BƯỚC 1: KHỞI TẠO MÔI TRƯỜNG & THIẾT LẬP CHROME PROFILE
        // =================================================================
        loadConfig();
        
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");
        
        String userProfilePath = "C:\\Chrome\\ChromeAutomation";
        options.addArguments("--user-data-dir=" + userProfilePath);

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
        	// =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();

            // =================================================================
            // GIAI ĐOẠN 2: TRUY CẬP PHÂN HỆ MÔN HỌC & IN DỮ LIỆU BAN ĐẦU
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 1: VÀO PAGE & IN BẢNG ĐẦU] =============");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Subject");
            Thread.sleep(3000); 

            System.out.println("[DATA] Danh sách môn học hiển thị khi vừa vào trang:");
            printTableData(driver);

            // =================================================================
            // GIAI ĐOẠN 3: TÌM KIẾM MÔN HỌC "cơ sở lập" & IN KẾT QUẢ TÌM KIẾM
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 2: TÌM KIẾM MÔN HỌC & IN BẢNG] =============");
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[@type='search'] | //input[contains(@placeholder,'tìm kiếm')]"
            )));
            searchField.clear();
            searchField.sendKeys("cơ sở lập");
            System.out.println("[ACTION] Đang lọc môn học với từ khóa: [cơ sở lập]");
            Thread.sleep(2000); 

            System.out.println("[DATA] Kết quả tìm kiếm hiển thị trên bảng:");
            printTableData(driver);

            // =================================================================
            // GIAI ĐOẠN 4: CLICK SỬA -> KIỂM TRA CHUYỂN ĐỔI NGÔN NGỮ -> IN BẢNG CUỐI
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 3: CHỈNH SỬA & TOGGLE CHECKBOX] =============");
            
            // Tìm và click nút Sửa (icon bút chì) của dòng đầu tiên
            WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//table//tbody//tr[contains(.,'Cơ sở lập trình')]//a[contains(@class,'edit')] " +
                "| //table//tbody//tr[1]//i[contains(@class,'edit') or contains(@class,'pen')]/.."
            )));
            js.executeScript("arguments[0].click();", editBtn);
            System.out.println("[ACTION] Đã mở Form chỉnh sửa.");
            Thread.sleep(2000); 

            // Định vị Checkbox "Tiếng Việt"
            WebElement tiengVietCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//input[@type='checkbox' and following-sibling::label[contains(text(),'Tiếng Việt')]]" +
                " | //input[@type='checkbox' and contains(@id,'Viet')]" +
                " | //input[@type='checkbox']"
            )));

            boolean isSelected = tiengVietCheckbox.isSelected();
            
            // LOGIC YÊU CẦU:
            // - Nếu đang là Tiếng Việt (isSelected = true) -> Bỏ tick (click để bỏ chọn)
            // - Nếu đang là Tiếng Anh (isSelected = false) -> Tick chọn (click để chọn)
            if (isSelected) {
                System.out.println("[STATUS] Môn học hiện tại là Tiếng Việt -> Tiến hành BỎ CHỌN.");
                js.executeScript("arguments[0].click();", tiengVietCheckbox);
            } else {
                System.out.println("[STATUS] Môn học hiện tại là Tiếng Anh -> Tiến hành CHỌN TIẾNG VIỆT.");
                js.executeScript("arguments[0].click();", tiengVietCheckbox);
            }
            Thread.sleep(1000);

            // Lưu thay đổi
            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(.,'Lưu')] | //button[@type='submit' and contains(.,'Lưu')] | //div[contains(@class,'modal-footer')]//button[contains(text(),'Lưu')]"
            )));
            js.executeScript("arguments[0].click();", saveBtn);
            System.out.println("[SUCCESS] Đã nhấn Lưu thay đổi.");
            Thread.sleep(3000); // Chờ lưu dữ liệu hoàn tất

            // In bảng kết quả sau khi chỉnh sửa
            System.out.println("\n============= [TIẾN TRÌNH 4: IN KẾT QUẢ SAU KHI SỬA] =============");
            System.out.println("[DATA] Danh sách kết quả môn học sau khi lưu cấu hình mới:");
            printTableData(driver);

            System.out.println("\n==================================================================");
            System.out.println("[SUCCESS] KỊCH BẢN KIỂM THỬ THAY ĐỔI NGÔN NGỮ HOÀN THÀNH AN TOÀN.");
            System.out.println("==================================================================\n");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản bị gián đoạn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
            }
            System.out.println("[INFO] Đã đóng trình duyệt.");
        }
    }

    /**
     * Quét cấu trúc lưới hiển thị (Table tbody) và ghi log ra console
     */
    private static void printTableData(WebDriver driver) {
        try {
            List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr"));
            if (rows.isEmpty() || (rows.size() == 1 && (rows.get(0).getText().contains("Không tìm thấy") || rows.get(0).getText().contains("No data")))) {
                System.out.println("   -> [Status] Grid trống. Không tìm thấy môn học nào.");
            } else {
                for (WebElement row : rows) {
                    String rowText = row.getText().trim().replace("\n", " | ");
                    if (!rowText.isEmpty()) {
                        System.out.println("   -> " + rowText);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("   -> [WARNING] Gặp sự cố trong lúc đọc dữ liệu bảng.");
        }
    }

    /**
     * Nạp tập tin thuộc tính cấu hình hệ thống config.properties
     */
    private static void loadConfig() {
        try {
            FileInputStream fis = new FileInputStream("config.properties");
            prop.load(fis);
            fis.close();
            System.out.println("[INFO] Nạp cấu hình thành công.");
        } catch (IOException e) {
            try {
                FileInputStream fis = new FileInputStream("src/config.properties");
                prop.load(fis);
                fis.close();
            } catch (IOException ex) {
                System.err.println("[WARNING] Không tìm thấy file config.properties.");
            }
        }
    }
}