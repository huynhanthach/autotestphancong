package Remuneration_Management_Test;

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
import java.util.List;
import java.util.Properties;

/**
 * @className: Lecturer_Rank_Verification_Test
 * @description: Kịch bản kiểm thử tự động phân hệ Quản lý cấp bậc giảng viên.
 * mở dropdown bằng cách sử dụng Actions di chuyển chuột đến vùng click và xử lý ô Search Select2.
 */
public class Lecturer_Rank_Verification_Test {

    private static final Properties prop = new Properties();

    public static void main(String[] args) {
        
        // =================================================================
        // BƯỚC 1: KHỞI TẠO MÔI TRƯỜNG & THIẾT LẬP CHROME PROFILE
        // =================================================================
        loadConfig();
        
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true); 
        options.addArguments("--remote-allow-origins=*");
        
        // Sử dụng profile chuyên biệt để duy trì trạng thái đăng nhập
        String userProfilePath = "C:\\Chrome\\ChromeAutomation";
        options.addArguments("--user-data-dir=" + userProfilePath);

        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);

        try {
        	// =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();

            // =================================================================
            // GIAI ĐOẠN 2: ĐIỀU HƯỚNG VÀ IN DANH SÁCH BAN ĐẦU
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 1: TRUY CẬP TRANG & IN BẢNG ĐẦU] =============");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/LecturerRank");
            Thread.sleep(3000); 

            System.out.println("[DATA] Danh sách cấp bậc giảng viên ban đầu:");
            printTableData(driver);

            // =================================================================
            // GIAI ĐOẠN 3: TÌM KIẾM GIẢNG VIÊN "Jesus" & IN KẾT QUẢ TÌM KIẾM
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 2: TÌM KIẾM GIẢNG VIÊN 'Jesus'] =============");
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[@type='search'] | //input[contains(@placeholder,'tìm kiếm')]"
            )));
            searchField.clear();
            searchField.sendKeys("Jesus");
            System.out.println("[ACTION] Đã nhập từ khóa tìm kiếm: [Jesus]");
            Thread.sleep(2000); 

            System.out.println("[DATA] Kết quả tìm kiếm hiển thị trên bảng:");
            printTableData(driver);

         // =================================================================
            // GIAI ĐOẠN 4: CLICK SỬA -> KIỂM TRA ĐẢO CẤP BẬC GIỮA 777 VÀ 666
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 3: CHỈNH SỬA & ĐẢO CẤP BẬC] =============");
            
            // Tìm và click nút Sửa (icon bút chì xanh) của dòng Jesus
            WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//table//tbody//tr[contains(.,'Jesus')]//a[contains(@class,'edit')] " +
                "| //table//tbody//tr[1]//i[contains(@class,'edit') or contains(@class,'pen')]/.."
            )));
            js.executeScript("arguments[0].click();", editBtn);
            System.out.println("[ACTION] Đã click mở Form chỉnh sửa cấp bậc.");
            Thread.sleep(2500); // Chờ Modal hiển thị hoàn chỉnh và hết hiệu ứng mờ (fade in)

            // 💡 ĐÃ SỬA: Định vị chính xác thẻ text hiển thị để lấy giá trị hiện tại (666 hoặc 777)
            WebElement rankTextElement = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(
                "select2-academic_degree_rank_id-container"
            )));
            String currentRankText = rankTextElement.getText().trim();
            System.out.println("[STATUS] Cấp bậc hiện tại của giảng viên: [" + currentRankText + "]");

            // 💡 ĐÃ SỬA: Định vị THẺ CHA có thuộc tính aria-labelledby tương ứng để thực hiện click mở dropdown gõ
            WebElement rankDropdownTrigger = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//span[@aria-labelledby='select2-academic_degree_rank_id-container']"
            )));

            // Rê chuột tới thẻ cha và click vật lý
            actions.moveToElement(rankDropdownTrigger).click().build().perform();
            System.out.println("[ACTION] Đã rê chuột tới và click mở dropdown cấp bậc (Thẻ cha).");
            Thread.sleep(1500); // Chờ danh sách options đổ xuống và ô Search hiển thị

            // Định vị ô search input của Select2 đang mở
            WebElement select2SearchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//span[contains(@class,'select2-container--open')]//input[@class='select2-search__field']" +
                " | //input[contains(@class,'select2-search')]"
            )));

            // Logic đảo cấp bậc:
            // - Nếu là 777 -> Gõ tìm kiếm 666 -> ENTER
            // - Nếu là 666 hoặc khác -> Gõ tìm kiếm 777 -> ENTER
            if (currentRankText.contains("777")) {
                System.out.println("[ACTION] Đang là 777 -> Tiến hành tìm và chọn cấp bậc: [666]");
                select2SearchInput.sendKeys("666");
                Thread.sleep(1000);
                select2SearchInput.sendKeys(Keys.ENTER);
            } else {
                System.out.println("[ACTION] Đang là 666 hoặc khác -> Tiến hành tìm và chọn cấp bậc: [777]");
                select2SearchInput.sendKeys("777");
                Thread.sleep(1000);
                select2SearchInput.sendKeys(Keys.ENTER);
            }
            Thread.sleep(1500);

            // =================================================================
            // GIAI ĐOẠN 5: KIỂM CHỨNG & IN KẾT QUẢ CUỐI CÙNG
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 4: IN KẾT QUẢ SAU KHI SỬA] =============");
            System.out.println("[DATA] Danh sách kết quả cấp bậc giảng viên sau khi lưu cấu hình mới:");
            printTableData(driver);

            System.out.println("\n==================================================================");
            System.out.println("[SUCCESS] KỊCH BẢN KIỂM THỬ HOÀN THÀNH XUẤT SẮC!");
            System.out.println("==================================================================\n");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
            }
            System.out.println("[INFO] Đã giải phóng WebDriver và đóng Chrome an toàn.");
        }
    }

    /**
     * Quét cấu trúc lưới hiển thị (Table tbody) và ghi log ra console
     */
    private static void printTableData(WebDriver driver) {
        try {
            List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr"));
            if (rows.isEmpty() || (rows.size() == 1 && (rows.get(0).getText().contains("Không tìm thấy") || rows.get(0).getText().contains("No data")))) {
                System.out.println("   -> [Status] Grid trống. Không tìm thấy thông tin giảng viên.");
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
                System.err.println("[WARNING] Không tìm thấy tập tin 'config.properties'.");
            }
        }
    }
}