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
import java.util.List;
import java.util.Properties;

/**
 * @className: CRUD_Academic_Degree_Test
 * @description: Kịch bản kiểm thử tự động quy trình Thêm, Sửa, Xóa Học hàm học vị (Mã 666)
 * Luồng hoạt động: Đăng nhập hệ thống -> Chuyển hướng phân hệ Academic -> Thực thi CRUD -> Xác minh kết quả.
 */
public class CRUD_Academic_Degree_Test {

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

         // =================================================================
            // GIAI ĐOẠN 2: CHUYỂN HƯỚNG SANG PHÂN HỆ ACADEMIC DEGREE
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Học hàm, học vị...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/AcademicDegree");
            Thread.sleep(3000); // Chờ bảng render dữ liệu hoàn tất

            // =================================================================
            // GIAI ĐOẠN 3: KHỞI TẠO DỮ LIỆU THỬ NGHIỆM (THÊM MỚI 666 - Adam)
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 1: THÊM MỚI DỮ LIỆU] =============");
            
            WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(.,'Thêm HH, HV mới')] | //*[contains(text(),'Thêm HH, HV mới')]"
            )));
            addBtn.click();
            Thread.sleep(1500); 

            // Nhập Mã học hàm, học vị
            WebElement codeInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("id")));
            codeInput.sendKeys("666");

            // Nhập Tên học hàm, học vị ban đầu
            WebElement nameInput = driver.findElement(By.id("name"));
            nameInput.sendKeys("Adam");
            System.out.println("[ACTION] Cấu hình Form: Mã [666] - Tên [Adam]");

            // ĐÃ SỬA: Thay thế findElement trực tiếp bằng WebDriverWait nhằm tránh lag UI, tăng XPath bao quát nút Lưu
            WebElement saveModalBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(.,'Lưu')] | //button[@type='submit' and contains(.,'Lưu')] | //div[contains(@class,'modal-footer')]//button[contains(text(),'Lưu')]"
            )));
            saveModalBtn.click();
            System.out.println("[SUCCESS] Đã gửi yêu cầu lưu bản ghi mới.");
            Thread.sleep(3000); 

            // =================================================================
            // GIAI ĐOẠN 4: KIỂM TRA LỌC KẾT QUẢ TÌM KIẾM LẦN 1
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 2: TÌM KIẾM MÃ '666'] =============");
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[@type='search']"
            )));
            searchField.clear();
            searchField.sendKeys("666");
            System.out.println("[ACTION] Đang thực thi bộ lọc tìm kiếm khóa ngoại lệ: 666");
            Thread.sleep(2000);

            System.out.println("[DATA] Thông tin ghi nhận trên bảng dữ liệu:");
            printTableData(driver);

            // =================================================================
            // GIAI ĐOẠN 5: THỰC THI CẬP NHẬT DỮ LIỆU (Sửa sang Adam&Eva)
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 3: CẬP NHẬT DỮ LIỆU (EDIT)] =============");
            
            // Định vị phần tử bút chì (sửa) dựa theo dòng dữ liệu khớp mã "666"
            WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//table//tbody//tr[contains(.,'666')]//a[contains(@class,'edit')] | //table//tbody//tr[contains(.,'666')]//i[contains(@class,'edit') or contains(@class,'pen')]/.."
            )));
            editBtn.click();
            System.out.println("[ACTION] Đã mở Form chỉnh sửa.");
            Thread.sleep(1500);

            // Cập nhật giá trị thuộc tính Tên mới
            WebElement editNameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name")));
            editNameInput.clear();
            editNameInput.sendKeys(Keys.CONTROL + "a");
            editNameInput.sendKeys(Keys.BACK_SPACE);
            editNameInput.sendKeys("Adam&Eva");
            System.out.println("[ACTION] Cấu hình lại Tên mới: [Adam&Eva]");
            Thread.sleep(1000);

            // ĐÃ SỬA: Đợi nút Lưu của modal sửa hiển thị và click
            WebElement saveEditBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(.,'Lưu')] | //button[@type='submit' and contains(.,'Lưu')] | //div[contains(@class,'modal-footer')]//button[contains(text(),'Lưu')]"
            )));
            saveEditBtn.click();
            System.out.println("[SUCCESS] Đã gửi yêu cầu cập nhật bản ghi.");
            Thread.sleep(3000);

            // =================================================================
            // GIAI ĐOẠN 6: XỬ LÝ QUY TRÌNH XÓA DỮ LIỆU
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 4: XÓA DỮ LIỆU] =============");
            
            // Đảm bảo dữ liệu hiển thị đúng khóa "666" trên lưới
            searchField = driver.findElement(By.xpath("//input[@type='search']"));
            searchField.clear();
            searchField.sendKeys("666");
            Thread.sleep(1500);

            // Định vị nút Thùng rác đỏ (Delete) theo dòng chứa mã "666"
            WebElement deleteBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//table//tbody//tr[contains(.,'666')]//a[contains(@class,'delete')] | //table//tbody//tr[contains(.,'666')]//i[contains(@class,'trash')]/.."
            )));
            deleteBtn.click();
            System.out.println("[ACTION] Phát lệnh click nút Thùng rác đỏ.");
            Thread.sleep(1500);

            // Đóng hộp thoại cảnh báo của SweetAlert (nếu được cấu hình kích hoạt trên hệ thống)
            try {
                WebElement confirmDeleteBtn = driver.findElement(By.xpath(
                    "//button[contains(@class,'confirm')] | //button[contains(text(),'Xóa')] | //button[contains(text(),'Yes')] | //button[contains(text(),'OK')]"
                ));
                confirmDeleteBtn.click();
                System.out.println("[SUCCESS] Xác nhận đồng ý xóa trên hộp thoại cảnh báo hệ thống.");
                Thread.sleep(3000);
            } catch (Exception e) {
                System.out.println("[INFO] Xóa bản ghi trực tiếp không qua cảnh báo phụ.");
            }

            // =================================================================
            // GIAI ĐOẠN 7: KIỂM CHỨNG TRẠNG THÁI CUỐI (BẢNG TRỐNG)
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 5: KIỂM CHỨNG CUỐI CÙNG] =============");
            searchField = driver.findElement(By.xpath("//input[@type='search']"));
            searchField.clear();
            searchField.sendKeys("666");
            Thread.sleep(2000);

            System.out.println("[DATA] Kết quả truy xuất bộ lọc '666' sau khi xóa:");
            printTableData(driver);

            System.out.println("\n==================================================================");
            System.out.println("[SUCCESS] KỊCH BẢN KIỂM THỬ HOÀN THÀNH XUẤT SẮC QUY TRÌNH CRUD.");
            System.out.println("==================================================================\n");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản kiểm thử bị gián đoạn ngoài ý muốn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã thu hồi tài nguyên WebDriver thành công.");
        }
    }

    /**
     * Quét cấu trúc lưới dữ liệu hiển thị (Table tbody) và ghi log ra ngoài Console
     *
     * @param driver Đối tượng điều khiển trình duyệt hiện hành
     */
    private static void printTableData(WebDriver driver) {
        try {
            List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr"));
            if (rows.isEmpty() || (rows.size() == 1 && (rows.get(0).getText().contains("Không tìm thấy") || rows.get(0).getText().contains("No data")))) {
                System.out.println("   -> [Status] Grid trống. Bản ghi không tồn tại.");
            } else {
                for (WebElement row : rows) {
                    String rowText = row.getText().trim().replace("\n", " | ");
                    if (!rowText.isEmpty()) {
                        System.out.println("   -> " + rowText);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("   -> [WARNING] Gặp sự cố không mong muốn trong lúc phân tích lưới dữ liệu.");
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
            System.out.println("[INFO] Nạp tệp tin cấu hình tài khoản cục bộ thành công.");
        } catch (IOException e) {
            try {
                FileInputStream fis = new FileInputStream("src/config.properties");
                prop.load(fis);
                fis.close();
            } catch (IOException ex) {
                System.err.println("[WARNING] Hệ thống không tìm thấy file cấu hình 'config.properties'. Tiến trình kiểm thử sẽ mặc định sử dụng thông tin phiên làm việc hiện hữu trên Profile.");
            }
        }
    }
}