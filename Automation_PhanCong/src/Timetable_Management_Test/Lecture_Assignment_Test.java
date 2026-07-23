package Timetable_Management_Test;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

/**
 * Kịch bản Kiểm thử Tự động: Phân công giảng dạy.
 * Luồng: Học kỳ 777 -> Ngành The Lampb Of God -> Lọc môn học -> Bật Popover Lớp -> Xóa GV cũ -> Gõ "Thạch" -> Lưu.
 */
public class Lecture_Assignment_Test {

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
            // GIAI ĐOẠN 1: XÁC THỰC TÀI KHOẢN (ĐĂNG NHẬP)
            // =================================================================
            System.out.println("[INFO] Bắt đầu luồng xác thực tài khoản...");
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

            System.out.println("[WAIT] Đang chờ phản hồi xác thực đa yếu tố (MFA)...");
            Thread.sleep(20000); 

            try { shortWait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))).click(); } catch (Exception e) {}
            try {
                shortWait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(),'Đăng nhập')] | //button[contains(text(),'Đăng nhập')] | //a[contains(@href,'Login')]"))).click();
            } catch (Exception e) {}

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[contains(text(),'thach.')] | //*[contains(@class,'user-name')] | //a[contains(@class,'nav-link')]//span")));
            System.out.println("[SUCCESS] Thiết lập phiên làm việc thành công.");
            Thread.sleep(2000); 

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
            Thread.sleep(5000);

            WebElement majorSearchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("select2-search__field")));
            majorSearchField.sendKeys("The Lampb Of God");
            Thread.sleep(5000);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//ul[contains(@id,'results')]//li[contains(text(),'The Lampb Of God')]"))).click();
            System.out.println("[SUCCESS] Đã chọn Ngành: The Lampb Of God.");
            Thread.sleep(5000); // Chờ ma trận bảng tải dữ liệu ban đầu

            // In dữ liệu ma trận tổng quan
            System.out.println("[INFO] Dữ liệu tổng hợp hiện tại: " + driver.findElement(By.xpath("//div[contains(@class,'alert') or contains(text(),'Số lớp')]")).getText().trim());

            // =================================================================
            // GIAI ĐOẠN 3: LỌC MÔN HỌC (Nhập môn Công nghệ thông tin)
            // =================================================================
            // Bấm mở ô Lọc môn học (Multi-select) dựa trên selector bạn gửi
            WebElement subjectDropdownBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@placeholder='Lọc môn học']/ancestor::div[contains(@class,'select2')] | //ul[contains(@class,'select2-selection__rendered') and .//input[@placeholder='Lọc môn học']]")
            ));
            subjectDropdownBtn.click();
            Thread.sleep(1000);

            // Bấm nút "Bỏ chọn tất cả"
            WebElement deselectAllBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Bỏ chọn tất cả')] | //*[contains(text(),'Bỏ chọn tất cả')]")
            ));
            deselectAllBtn.click();
            System.out.println("[SUCCESS] Đã click: Bỏ chọn tất cả môn học.");
            Thread.sleep(1000);

            // Gõ "Nhập môn Công nghệ thông tin" vào ô input
            WebElement subjectSearchField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Lọc môn học' or @class='select2-search__field']")
            ));
            subjectSearchField.sendKeys("Nhập môn Công nghệ thông tin");
            Thread.sleep(1000);

            // Chọn môn "Nhập môn Công nghệ thông tin" từ kết quả hiển thị
            WebElement targetSubjectOpt = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//ul[contains(@id,'subjectFilter-results')]//li[contains(.,'Nhập môn Công nghệ thông tin')] | //li[contains(text(),'Nhập môn Công nghệ thông tin')]")
            ));
            targetSubjectOpt.click();
            
            // Nhấn ESCAPE để đóng dropdown môn học an toàn mà không gây reload trang
            subjectSearchField.sendKeys(Keys.ESCAPE);
            System.out.println("[SUCCESS] Đã cấu hình bộ lọc môn: Nhập môn Công nghệ thông tin.");
            Thread.sleep(3000);

            // =================================================================
            // GIAI ĐOẠN 4: GIẢI PHÁP TỐI GIẢN - BỎ SCROLL INTO VIEW (CHỐNG LỆCH FORM)
            // =================================================================
            System.out.println("[INFO] Đang tìm kiếm ô lớp 'Chưa phân công'...");

            // 1. Tìm đúng button Chưa phân công trong hàng môn học mục tiêu
            WebElement targetClass = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//tr[@id='71ITBS10103-777-25203']//button[contains(.,'Chưa phân') or contains(@class,'unassigned')]"
            )));

            String dynamicClassId = targetClass.getAttribute("id").trim();
            System.out.println("[SUCCESS] Phát hiện lớp trống. ID lớp: " + dynamicClassId);

            // KHÔNG DÙNG scrollIntoView() nữa để tránh trình duyệt tự nhảy toạ độ Popover
            // Ta dùng Actions rê chuột nhẹ nhàng để kéo màn hình tự nhiên nếu phần tử nằm khuất dưới
            org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(driver);
            
            System.out.println("[INFO] Đang di chuyển màn hình tự nhiên đến ô lớp học...");
            actions.moveToElement(targetClass).perform(); 
            Thread.sleep(1500); // Chờ 1.5 giây để màn hình đứng im hoàn toàn

            //Click 3 lần tranh bug vang ô thật nhẹ bằng lệnh click tiêu chuẩn của Selenium (Không dùng JS Click ngầm)
            System.out.println("[INFO] Click vào ô chưa phân công...");
            targetClass.click();
            Thread.sleep(1500);
            targetClass.click();
            Thread.sleep(1500);
            targetClass.click();
            
            // Chờ 3 giây cố định để hiệu ứng mở form bung ra từ từ ngay tại chỗ
            System.out.println("[WAIT] Chờ 3 giây xem bảng đã hiện ra ngay ngắn chưa...");
            Thread.sleep(3000); 

            // Kiểm tra xem Popover đã hiện lên và có class 'show' chưa
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".popover.show")));

            // =================================================================
            // CÁC BƯỚC CHỌN GIẢNG VIÊN NỘI BỘ (Chạy tiếp khi form đã đứng im)
            // =================================================================
            System.out.println("[INFO] Bắt đầu tương tác với ô chọn Giảng viên...");
            WebElement lecturerDropdown = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//div[contains(@class,'popover') and contains(@class,'show')]//span[contains(@class,'select2-selection--single')]"
            )));
            
            // Click bằng Actions vào dropdown cho an toàn toạ độ
            actions.moveToElement(lecturerDropdown).click().perform();
            Thread.sleep(1500);

            // Gõ chữ tìm thầy Thạch
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//span[contains(@class,'select2-container--open')]//input[@class='select2-search__field']"
            )));
            searchField.sendKeys("Thạch");
            Thread.sleep(2000); 

            // Chọn thầy Thạch từ danh sách
            WebElement thachOption = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//ul[contains(@id,'results')]//li[contains(text(),'Thạch') or text()='Thạch']"
            )));
            thachOption.click();
            Thread.sleep(1000);

            // Bấm nút tích xanh để hoàn tất
            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//div[contains(@class,'popover') and contains(@class,'show')]//button[contains(@class,'btn-assign') and @data-id='" + dynamicClassId + "']"
            )));
            actions.moveToElement(saveBtn).click().perform();

            Thread.sleep(4000);
            System.out.println("[SUCCESS] Hoàn thành phân công mượt mà cho lớp: " + dynamicClassId);
        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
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
                System.err.println("[FATAL] Lỗi cấu hình: File 'config.properties' không tồn tại.");
            }
        }
    }
}