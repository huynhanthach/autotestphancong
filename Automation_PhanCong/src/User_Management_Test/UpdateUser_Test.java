package User_Management_Test;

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


public class UpdateUser_Test {

   
    private static final Properties prop = new Properties();

    public static void main(String[] args) {

        // Bước 1: Nạp cấu hình hệ thống từ file config.properties.
        loadConfig();

        // Bước 2: Đọc thông tin đăng nhập 
        String username = prop.getProperty("VLU_USERNAME").trim();
        String password = prop.getProperty("VLU_PASSWORD").trim();

        // Tạo dữ liệu cập nhật ngẫu nhiên để tránh trùng lặp dữ liệu text
        String uniqueId = String.valueOf(System.currentTimeMillis() / 100000);
        String searchKey = "GV"; // Từ khóa tìm kiếm bản ghi cần sửa (Có thể đổi thành mã cụ thể)
        String updatedTenGV = "Giảng Viên Cập Nhật " + uniqueId;

        // Cấu hình trình duyệt Chrome trước khi khởi tạo WebDriver.
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true);
        options.addArguments("--remote-allow-origins=*");

        // Khởi tạo ChromeDriver và mở rộng cửa sổ trình duyệt.
        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        // Khởi tạo các đối tượng chờ cho các tình huống đồng bộ giao diện.
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        // Khởi tạo JavascriptExecutor để tương tác với các phần tử ẩn.
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            // ================================================================
            // PHASE 1: ĐĂNG NHẬP HỆ THỐNG
            // ================================================================
            System.out.println("[INFO] Bắt đầu tiến trình đăng nhập hệ thống.");

            // Truy cập trực tiếp trang đăng nhập của hệ thống.
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/Account/Login");

            // Chọn phương thức đăng nhập thông qua tài khoản Văn Lang/Microsoft.
            WebElement vluLoginButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, 'Challenge')] "
                            + "| //button[contains(., 'Văn Lang')] "
                            + "| //a[contains(., 'Đăng nhập')] "
                            + "| //button[@type='submit']")
            ));
            vluLoginButton.click();

            // Nhập email tài khoản Microsoft.
            WebElement emailField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("i0116"))
            );
            emailField.sendKeys(username);

            // Chuyển sang bước nhập mật khẩu.
            WebElement nextButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))
            );
            nextButton.click();

            // Chờ giao diện Microsoft hiển thị trường mật khẩu.
            Thread.sleep(2000);

            // Nhập mật khẩu tài khoản.
            WebElement passwordField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("i0118"))
            );
            passwordField.sendKeys(password);

            // Gửi yêu cầu đăng nhập.
            WebElement signInButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))
            );
            signInButton.click();

            // Chờ người dùng xác nhận MFA/OTP trên thiết bị di động.
            System.out.println("[WAIT] Đang chờ xác nhận MFA trên thiết bị di động...");
            Thread.sleep(20000);

            // Xử lý màn hình “Stay signed in?” nếu Microsoft hiển thị.
            try {
                WebElement staySignedInButton = shortWait.until(
                        ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))
                );
                staySignedInButton.click();
            } catch (Exception e) {}

            // Xử lý bước điều hướng đăng nhập trung gian của hệ thống nếu phát sinh.
            try {
                WebElement finalLoginButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[contains(text(),'Đăng nhập')] "
                                + "| //button[contains(text(),'Đăng nhập')] "
                                + "| //a[contains(@href,'Login')]")
                ));
                finalLoginButton.click();
            } catch (Exception e) {}

            // Xác minh đăng nhập thành công.
            WebElement userProfileName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//span[contains(text(),'thach.')] "
                            + "| //*[contains(@class,'user-name')] "
                            + "| //a[contains(@class,'nav-link')]//span")
            ));
            System.out.println("[SUCCESS] Đăng nhập thành công. Tài khoản hiện hành: " + userProfileName.getText());
            Thread.sleep(3000);

            // ================================================================
            // PHASE 2: ĐIỀU HƯỚNG VÀ TÌM KIẾM BẢN GHI CẦN CẬP NHẬT
            // ================================================================
            System.out.println("[INFO] Đang điều hướng đến phân hệ Quản lý người dùng.");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/User");

            // Xác minh bảng danh sách người dùng đã được tải thành công.
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("tblUser")));

            // Tìm kiếm bản ghi cần sửa thông qua ô Filter ô tìm kiếm toàn cục của DataTable
            WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'dataTables_filter')]//input[@type='search'] | //div[@id='tblUser_filter']//input")
            ));
            searchInput.clear();
            searchInput.sendKeys(searchKey);
            System.out.println("[INFO] Đã lọc danh sách người dùng theo từ khóa: " + searchKey);
            Thread.sleep(3000); // Chờ Ajax lọc danh sách dòng của bảng hiển thị

            // ================================================================
            // PHASE 3: KIỂM THỬ CHỨC NĂNG CẬP NHẬT THÔNG TIN (UPDATE USER)
            // ================================================================
            System.out.println("[INFO] Kích hoạt tiến trình Chỉnh sửa thông tin người dùng.");

            // 1. Tìm nút Sửa (icon chiếc bút vẽ / feather-edit) của hàng đầu tiên hiển thị sau khi lọc dữ liệu
            WebElement editIcon = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//table[@id='tblUser']//tbody//tr[1]//i[contains(@class,'feather-edit') or contains(@class,'edit')]")
            ));
            
            // Dùng JavaScript để click trực tiếp vào icon nút sửa tránh bị lệch tọa độ
            js.executeScript("arguments[0].click();", editIcon);
            System.out.println("[INFO] Đã nhấp chọn nút Sửa bản ghi.");

            // 2. Chờ biểu mẫu (user-form) hiển thị công khai trên popup Dialog
            WebElement userForm = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("user-form"))
            );
            Thread.sleep(1500);

            // 3. Thực hiện thay đổi thông tin
            WebElement inputTenGV = userForm.findElement(By.id("full_name"));
            inputTenGV.clear();
            inputTenGV.sendKeys(updatedTenGV);
            System.out.println("[INFO] Đã cập nhật Tên giảng viên mới: " + updatedTenGV);

            // 4. Thay đổi Loại giảng viên thành "Thỉnh giảng" ('TG') bằng JavaScript thông qua Select2 gốc
            js.executeScript(
                    "var s = document.getElementById('type');"
                            + "s.value = 'TG';"
                            + "s.dispatchEvent(new Event('change'));"
            );
            System.out.println("[INFO] Đã đổi loại giảng viên sang: Thỉnh giảng.");
            Thread.sleep(1000);

            // 5. Thay đổi Vai trò (Role) sang "Bộ môn" ('8c78995c-c174-4995-9635-fd701054f759') bằng JavaScript
            js.executeScript(
                    "var s = document.getElementById('role_id');"
                            + "s.value = '8c78995c-c174-4995-9635-fd701054f759';"
                            + "s.dispatchEvent(new Event('change'));"
            );
            System.out.println("[INFO] Đã đổi vai trò sang: Bộ môn.");
            Thread.sleep(1000);

            // 6. Gửi dữ liệu biểu mẫu cập nhật (Bấm nút Lưu)
            WebElement saveButton = userForm.findElement(
                    By.xpath(".//button[@type='submit' and contains(.,'Lưu')]")
            );
            js.executeScript("arguments[0].click();", saveButton);
            System.out.println("[INFO] Đã gửi yêu cầu lưu thông tin cập nhật.");

            // 7. Xác minh thông báo Toast Success báo cập nhật dữ liệu thành công
            WebElement toastMessage = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.className("toast-success"))
            );
            System.out.println("[SUCCESS] Cập nhật người dùng hoàn tất! Phản hồi hệ thống: " + toastMessage.getText());

            // Giữ giao diện 5 giây để quan sát dữ liệu mới được cập nhật trên bảng
            Thread.sleep(5000);

        } catch (Exception e) {
            System.err.println("[ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Đóng trình duyệt và giải phóng tài nguyên WebDriver.
            driver.quit();
            System.out.println("[INFO] Đã đóng WebDriver. Kết thúc kiểm thử cập nhật.");
        }
    }

    
    private static void loadConfig() {
        try {
            FileInputStream fis = new FileInputStream("config.properties");
            prop.load(fis);
            fis.close();
            System.out.println("[INFO] Đã đọc file config.properties tại thư mục gốc.");
        } catch (IOException e) {
            try {
                FileInputStream fis = new FileInputStream("src/config.properties");
                prop.load(fis);
                fis.close();
                System.out.println("[INFO] Đã đọc file config.properties tại thư mục src.");
            } catch (IOException ex) {
                System.err.println("[ERROR] Không tìm thấy file config.properties.");
            }
        }
    }
}