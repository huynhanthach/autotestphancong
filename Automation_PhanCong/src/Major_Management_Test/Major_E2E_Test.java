package Major_Management_Test;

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
import java.util.Properties;

/**
 * Lớp kiểm thử liên hoàn phân hệ Quản lý ngành:
 * Thêm ngành mới -> Tìm kiếm & Cập nhật -> Tìm kiếm & Xóa -> Xác nhận SweetAlert.
 */
public class Major_E2E_Test {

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
        
        // Khởi tạo bộ Actions toàn cục để điều hướng tọa độ chuột
        Actions actions = new Actions(driver);

        // Khai báo các biến dữ liệu kiểm thử bị thiếu
        String testMaNganh = "KTPM5554";
        String testTenNganh = "Kỹ thuật phần mềm mẫu";
        String testTenVietTat = "KTPM_TEST";
        String updateTenNganh = "Kỹ thuật phần mềm nâng cao";

        try {
        	
                    // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
                    // =================================================================
                	LoginByProChrome loginPage = new LoginByProChrome(driver);
                    loginPage.executeLogin();

            // =================================================================
            // PHASE 2: THÊM MỚI NGÀNH HỌC (CREATE MAJOR)
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Quản lý ngành.");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Major");
            Thread.sleep(3000);

            // 1. Click nút mở form Thêm ngành mới
            WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'createNew')] | //button[contains(.,'Thêm ngành')]")
            ));
            createBtn.click();

            // 2. Chờ form popup hiển thị dựa theo ID 'major-form' từ HTML
            WebElement majorForm = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("major-form")));
            Thread.sleep(1000);

            // 3. Nhập dữ liệu văn bản văn phòng qua ID chuẩn xác
            majorForm.findElement(By.id("id")).sendKeys(testMaNganh);
            majorForm.findElement(By.id("name")).sendKeys(testTenNganh);
            majorForm.findElement(By.id("abbreviation")).sendKeys(testTenVietTat);

            // 4. Đồng bộ hóa Dropdown Select2 CTĐT (Chọn 'Tiêu chuẩn' - value = "0")
            js.executeScript("var s = document.getElementById('program_type'); s.value = '0'; s.dispatchEvent(new Event('change'));");
            System.out.println("[INFO] Đã điền đầy đủ thông tin biểu mẫu Thêm mới.");
            Thread.sleep(1000);

            // 5. Submit biểu mẫu thêm mới
            WebElement saveButton = majorForm.findElement(By.xpath(".//button[@type='submit' and contains(.,'Lưu')]"));
            js.executeScript("arguments[0].click();", saveButton);
            System.out.println("[INFO] Đã gửi yêu cầu lưu Ngành mới.");

            // 6. Tự động tương tác click nút thông báo thành công (SweetAlert2/Modal)
            closeSweetAlertPopup(wait);
            Thread.sleep(1000);

            // =================================================================
            // PHASE 3: TÌM KIẾM VÀ CẬP NHẬT NGÀNH (SEARCH & UPDATE)
            // =================================================================
            System.out.println("[INFO] Bắt đầu tiến trình Tìm kiếm & Chỉnh sửa bản ghi.");
            
            // 1. Thực hiện tìm kiếm bản ghi qua Mã ngành vừa tạo
            executeSearch(wait, testMaNganh);

            // 2. Click nút Sửa (icon chiếc bút) của dòng vừa tìm được
            WebElement editIcon = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//table//tbody//tr[contains(., '" + testMaNganh + "')]//i[contains(@class,'feather-edit') or contains(@class,'edit')] | //table//tbody//tr[1]//a[contains(@class,'edit')]")
            ));
            js.executeScript("arguments[0].click();", editIcon);
            System.out.println("[INFO] Đã mở biểu mẫu cập nhật thông tin.");

            // 3. Chờ form hiển thị và chỉnh sửa thông tin Tên ngành & CTĐT
            majorForm = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("major-form")));
            Thread.sleep(1000);

            WebElement inputName = majorForm.findElement(By.id("name"));
            inputName.clear();
            inputName.sendKeys(updateTenNganh);

            // Đổi CTĐT sang 'Đặc biệt' (value = "1")
            js.executeScript("var s = document.getElementById('program_type'); s.value = '1'; s.dispatchEvent(new Event('change'));");
            System.out.println("[INFO] Đã cập nhật Tên ngành mới: " + updateTenNganh);

            // 4. Click Lưu thông tin chỉnh sửa
            saveButton = majorForm.findElement(By.xpath(".//button[@type='submit' and contains(.,'Lưu')]"));
            js.executeScript("arguments[0].click();", saveButton);
            
            closeSweetAlertPopup(wait);
            Thread.sleep(1000);

            // =================================================================
            // PHASE 4: TÌM KIẾM VÀ XÓA NGÀNH (SEARCH & DELETE)
            // =================================================================
            System.out.println("[INFO] Bắt đầu tiến trình Tìm kiếm & Xóa bản ghi.");

            // 1. Tìm kiếm lại bản ghi sau khi đã update
            executeSearch(wait, testMaNganh);

            // 2. Click icon Thùng rác để kích hoạt lệnh xóa bản ghi
            WebElement deleteIcon = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//table//tbody//tr[contains(., '" + testMaNganh + "')]//i[contains(@class,'feather-trash-2') or contains(@class,'delete')] | //table//tbody//tr[1]//a[contains(@class,'delete')]")
            ));
            js.executeScript("arguments[0].click();", deleteIcon);
            System.out.println("[INFO] Đã nhấp chọn lệnh Xóa bản ghi.");
            Thread.sleep(1000);

            // 3. Xác nhận đồng ý Xóa trên SweetAlert cảnh báo hệ thống
            try {
                WebElement confirmDeleteBtn = shortWait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@class,'swal2-confirm')] | //button[contains(.,'Xóa')] | //button[contains(.,'Yes')]")
                ));
                js.executeScript("arguments[0].click();", confirmDeleteBtn);
                System.out.println("[INFO] Đã xác nhận đồng ý Xóa trên Popup cảnh báo.");
            } catch (Exception e) {
                try { driver.switchTo().alert().accept(); } catch (Exception ex) {}
            }

            // 4. Chờ và trích xuất thông báo thành công cuối cùng
            WebElement toastMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("toast-success")));
            System.out.println("[SUCCESS] Chu trình E2E Quản lý ngành HOÀN TẤT TUYỆT ĐỐI! Kết quả: " + toastMessage.getText());
            Thread.sleep(1000);

        } catch (Exception e) {
            System.err.println("[ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("[INFO] Đã đóng trình duyệt an toàn.");
        }
    }

    /**
     * Hàm dùng chung hỗ trợ thực thi thao tác Tìm kiếm trên DataTable
     */
    private static void executeSearch(WebDriverWait wait, String key) throws InterruptedException {
        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//input[@type='search' or contains(@placeholder, 'Tìm kiếm')]")
        ));
        searchInput.clear();
        searchInput.sendKeys(key);
        System.out.println("[INFO] Đã lọc bảng theo mã: " + key);
        Thread.sleep(1000); // Chờ bộ lọc làm mới danh sách dòng hiển thị
    }

    /**
     * Hàm dùng chung hỗ trợ đóng các cửa sổ popup SweetAlert2 bật lên sau khi bấm Lưu
     */
    private static void closeSweetAlertPopup(WebDriverWait wait) {
        try {
            WebElement confirmOkButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'swal2-confirm')] | //button[contains(text(),'OK')] | //button[contains(text(),'Xác nhận')]")
            ));
            confirmOkButton.click();
            System.out.println("[AUTO] Đã đóng cửa sổ popup phản hồi thành công.");
        } catch (Exception e) {
            System.out.println("[INFO] Không phát sinh hộp thoại popup.");
        }
    }

    /**
     * Nạp dữ liệu cấu hình từ file config.properties.
     */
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