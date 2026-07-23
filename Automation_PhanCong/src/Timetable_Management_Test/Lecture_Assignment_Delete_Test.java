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
 * Kịch bản Kiểm thử Tự động: Xóa Phân công giảng dạy.
 * Luồng: Đăng nhập -> Chọn Học kỳ -> Ngành -> Lọc Môn ->
 *        Quét tìm lớp ĐÃ PHÂN CÔNG -> Bật Popover -> Lấy mã lớp ->
 *        Bấm nút Thùng rác -> Nhập mã lớp vào Pop-up -> Xác nhận Xoá.
 */
public class Lecture_Assignment_Delete_Test {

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
        Actions actions = new Actions(driver);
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
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[contains(@id,'select2-term-container')]/ancestor::span[contains(@class,'select2')]"))).click();
            Thread.sleep(1000);
            driver.findElement(By.className("select2-search__field")).sendKeys("777");
            Thread.sleep(1000);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//ul[contains(@id,'results')]//li[contains(.,'777')]"))).click();

            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[contains(@id,'select2-major-container')]/ancestor::span[contains(@class,'select2')]"))).click();
            Thread.sleep(2000);
            driver.findElement(By.className("select2-search__field")).sendKeys("The Lampb Of God");
            Thread.sleep(2000);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//ul[contains(@id,'results')]//li[contains(.,'The Lampb Of God')]"))).click();
            Thread.sleep(5000); // Chờ load ma trận

            // =================================================================
            // GIAI ĐOẠN 3: TÌM KIẾM Ô ĐÃ PHÂN CÔNG BẤT KỲ TRÊN LƯỚI
            // =================================================================
            System.out.println("[INFO] Đang quét ma trận để tìm lớp ĐÃ ĐƯỢC PHÂN CÔNG...");
            
            // Tìm một button trong bảng không chứa chữ "Chưa phân" và có độ dài text > 1 (chứa tên GV)
            WebElement assignedClass = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//table//tbody//tr//td//button[not(contains(., 'Chưa phân')) and string-length(normalize-space(.)) > 2]")
            ));

            System.out.println("[SUCCESS] Đã tìm thấy một lớp được phân công cho giảng viên: " + assignedClass.getText().trim());
            
            actions.moveToElement(assignedClass).perform();
            Thread.sleep(2000);
            assignedClass.click();
            Thread.sleep(2000);
            assignedClass.click(); // Click đúp nhẹ để đảm bảo mở Popover
            Thread.sleep(2000);
            assignedClass.click();
            // Wait popover xuất hiện
            WebElement popover = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".popover.show")));
            
            // =================================================================
            // GIAI ĐOẠN 4: LẤY MÃ LỚP VÀ TIẾN HÀNH XÓA
            // =================================================================
            // 4.1 Lấy tiêu đề Popover chứa mã lớp (Ví dụ: "231_71ITNW40703_0101 (0 SV)")
            WebElement popoverHeader = popover.findElement(By.cssSelector(".popover-header"));
            String fullHeaderText = popoverHeader.getText().trim();
            
            // Cắt chuỗi để chỉ lấy mã lớp (bỏ phần "(0 SV)" phía sau)
            String classCode = fullHeaderText.split(" ")[0].trim();
            System.out.println("[INFO] Mã lớp học phần trích xuất được: " + classCode);

            // 4.2 Bấm nút thùng rác (xóa)
            WebElement trashButton = popover.findElement(By.xpath(".//button[contains(@class,'btn-danger') or .//i[contains(@class,'trash')]]"));
            actions.moveToElement(trashButton).click().perform();
            System.out.println("[INFO] Đã click nút Thùng rác.");

            // =================================================================
            // GIAI ĐOẠN 5: XỬ LÝ POP-UP XÁC NHẬN BẢO MẬT (Dựa trên image_898f60.png)
            // =================================================================
            System.out.println("[WAIT] Chờ Pop-up yêu cầu nhập mã lớp xác nhận...");
            
            // Tìm ô input trong dialog thông báo
            WebElement confirmInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[@role='dialog' or contains(@class,'swal2-container')]//input[@type='text']")
            ));
            
            // Gõ mã lớp vừa lấy được vào ô input
            System.out.println("[INFO] Đang nhập mã lớp: " + classCode + " vào ô xác nhận.");
            confirmInput.sendKeys(classCode);
            Thread.sleep(1000);

            // Bấm nút "Xoá"
            WebElement confirmDeleteBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@role='dialog' or contains(@class,'swal2-container')]//button[contains(text(), 'Xoá') or contains(text(), 'Xóa')]")
            ));
            confirmDeleteBtn.click();
            
            System.out.println("[SUCCESS] Đã xác nhận xóa phân công thành công!");
            Thread.sleep(3000); // Chờ Toast thông báo xóa thành công hiển thị (nếu có)

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã giải phóng tài nguyên WebDriver.");
        }
    }

    private static void loadConfig() {
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            prop.load(fis);
        } catch (IOException e) {
            try (FileInputStream fis = new FileInputStream("src/config.properties")) {
                prop.load(fis);
            } catch (IOException ex) {
                System.err.println("[FATAL] Không tìm thấy file config.");
            }
        }
    }
}