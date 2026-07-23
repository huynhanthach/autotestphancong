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


public class Search_DeleteUser_Test {

   
    private static final Properties prop = new Properties();

    public static void main(String[] args) {

        // Bước 1: Nạp cấu hình hệ thống từ file config.properties.
        loadConfig();

        // Bước 2: Đọc thông tin đăng nhập 
        String username = prop.getProperty("VLU_USERNAME").trim();
        String password = prop.getProperty("VLU_PASSWORD").trim();

        // Cấu hình trình duyệt Chrome trước khi khởi tạo WebDriver.
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true);
        options.addArguments("--remote-allow-origins=*");

        // Khởi tạo ChromeDriver và mở rộng cửa sổ trình duyệt.
        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        // Khởi tạo các đối tượng chờ để đồng bộ thao tác với giao diện.
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        // Khởi tạo JavascriptExecutor để hỗ trợ click các phần tử khó tương tác.
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            // ================================================================
            // PHASE 1: ĐĂNG NHẬP HỆ THỐNG
            // ================================================================
            System.out.println("[INFO] Bắt đầu kiểm thử chức năng Đăng nhập.");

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

            // Chờ giao diện Microsoft chuyển sang màn hình nhập mật khẩu.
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

            // Chờ người dùng hoàn tất xác thực MFA trên thiết bị di động.
            System.out.println("[WAIT] Đang chờ xác nhận MFA trên thiết bị di động...");
            Thread.sleep(20000);

            // Xử lý màn hình “Stay signed in?” nếu Microsoft hiển thị.
            try {
                WebElement staySignedInButton = shortWait.until(
                        ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))
                );
                staySignedInButton.click();
                System.out.println("[INFO] Đã xử lý màn hình duy trì trạng thái đăng nhập.");
            } catch (Exception e) {
                System.out.println("[INFO] Không xuất hiện màn hình duy trì trạng thái đăng nhập.");
            }

            // Xử lý bước điều hướng trung gian nếu hệ thống hiển thị.
            try {
                WebElement finalLoginButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[contains(text(),'Đăng nhập')] "
                                + "| //button[contains(text(),'Đăng nhập')] "
                                + "| //a[contains(@href,'Login')]")
                ));
                finalLoginButton.click();
            } catch (Exception e) {
                System.out.println("[INFO] Người dùng đã được điều hướng trực tiếp đến Dashboard.");
            }

            // Xác minh trạng thái đăng nhập thành công qua thông tin người dùng.
            WebElement userProfileName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//span[contains(text(),'thach.')] "
                            + "| //*[contains(@class,'user-name')] "
                            + "| //a[contains(@class,'nav-link')]//span")
            ));

            System.out.println("[SUCCESS] Đăng nhập thành công. Tài khoản hiện hành: "
                    + userProfileName.getText());

            // Chờ Dashboard tải hoàn tất trước khi chuyển sang phân hệ Người dùng.
            Thread.sleep(4000);

            // ================================================================
            // PHASE 2: TÌM KIẾM NGƯỜI DÙNG
            // ================================================================
            System.out.println("[INFO] Đang điều hướng đến phân hệ Quản lý người dùng.");

            // Truy cập trực tiếp trang danh sách người dùng.
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/User");

            // Xác định ô tìm kiếm của bảng dữ liệu người dùng.
            WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'dataTables_filter')]//input[@type='search'] "
                            + "| //div[@id='tblUser_filter']//input")
            ));

            // Nhập từ khóa tìm kiếm để lọc danh sách người dùng.
            String searchKey = "Jesus";
            searchInput.clear();
            searchInput.sendKeys(searchKey);

            System.out.println("[INFO] Đã nhập từ khóa tìm kiếm: " + searchKey);

            // Chờ DataTable/Ajax hoàn tất cập nhật kết quả tìm kiếm.
            Thread.sleep(3000);

            // ================================================================
            // PHASE 3: KIỂM THỬ CHỨC NĂNG XÓA NGƯỜI DÙNG
            // ================================================================
            System.out.println("[INFO] Bắt đầu kiểm thử chức năng Xóa người dùng.");

            // Xác định biểu tượng xóa của bản ghi đầu tiên trong danh sách kết quả.
            WebElement deleteIcon = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//table[@id='tblUser']//tbody//tr[1]//i[contains(@class,'feather-trash-2')]")
            ));

            // Sử dụng JavaScript click để tránh lỗi phần tử bị che hoặc không click được trực tiếp.
            js.executeScript("arguments[0].click();", deleteIcon);
            System.out.println("[INFO] Đã chọn thao tác xóa bản ghi đầu tiên.");

            // Chờ hộp thoại xác nhận xóa hiển thị.
            Thread.sleep(2000);

            // Xác nhận thao tác xóa trên SweetAlert, popup hệ thống hoặc alert trình duyệt.
            try {
                WebElement confirmDeleteButton = shortWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(@class,'confirm')] "
                                + "| //button[contains(.,'Xóa')] "
                                + "| //button[contains(.,'Yes')] "
                                + "| //a[contains(@class,'btn-ok')]")
                ));

                js.executeScript("arguments[0].click();", confirmDeleteButton);
                System.out.println("[INFO] Đã xác nhận xóa trên popup của hệ thống.");

            } catch (Exception e) {
                try {
                    driver.switchTo().alert().accept();
                    System.out.println("[INFO] Đã xác nhận xóa trên alert của trình duyệt.");

                } catch (Exception ex) {
                    System.out.println("[INFO] Không xuất hiện hộp thoại xác nhận xóa.");
                }
            }

            // Xác minh hệ thống hiển thị thông báo xóa thành công.
            WebElement toastMessage = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.className("toast-success"))
            );

            System.out.println("[SUCCESS] Xóa người dùng thành công. Phản hồi hệ thống: "
                    + toastMessage.getText());

            // Chờ bảng dữ liệu cập nhật sau khi xóa bản ghi.
            Thread.sleep(5000);

        } catch (Exception e) {
            // Ghi nhận chi tiết lỗi nếu kịch bản kiểm thử bị gián đoạn.
            System.err.println("[ERROR] Tiến trình kiểm thử bị gián đoạn: " + e.getMessage());
            e.printStackTrace();

        } finally {
            // Đóng trình duyệt và giải phóng tài nguyên WebDriver.
            driver.quit();
            System.out.println("[INFO] Đã đóng trình duyệt. Kết thúc phiên kiểm thử.");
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

