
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
 * @className: dongiavaheso
 * @description: Kịch bản kiểm thử tự động phân hệ Quản lý đơn giá & hệ số:
 * - Khởi tạo trình duyệt và xử lý xác thực đăng nhập (nếu hết session).
 * - Điều hướng tới trang Quản lý đơn giá & hệ số.
 * - Bấm nút bút chì mở form chỉnh sửa.
 * - Nhập số 666 vào ô đơn giá.
 * - Bấm nút Lưu.
 * - Thực hiện lệnh in trang (Ctrl + P).
 * - Bấm nút xóa (thùng rác) bản ghi.
 */
public class dongiavaheso {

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
        
        // Khởi tạo bộ Actions toàn cục để điều hướng phím tắt
        Actions actions = new Actions(driver);

        // Biến lưu trữ từ khóa dòng dữ liệu cần thao tác (mặc định lấy dòng TA2 hoặc dòng đầu tiên)
        String targetCode = "TA2";

        try {
            // =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();

            // =================================================================
            // GIAI ĐOẠN 2: CHUYỂN HƯỚNG SANG PHÂN HỆ QUẢN LÝ ĐƠN GIÁ & HỆ SỐ
            // =================================================================
            System.out.println("[INFO] Điều hướng tới trang Quản lý đơn giá & hệ số...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/PriceCoefficient");
            Thread.sleep(3000); 

         // =================================================================
            // GIAI ĐOẠN 3: THỰC THI QUY TRÌNH (SỬA -> NHẬP 666 -> LƯU -> IN -> XÓA)
            // =================================================================
            System.out.println("\n============= [BẮT ĐẦU LUỒNG THAO TÁC GIAO DIỆN] =============");

            // Đảm bảo bảng dữ liệu đã load xong các dòng dữ liệu
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table//tbody//tr")));
            Thread.sleep(2000); // Tạm dừng nhẹ để bảng ổn định hẳn

            // 1. Tìm và bấm nút bút chì (Sử dụng cú pháp linh hoạt hơn để không bị kẹt)
            WebElement editButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//tr[1]//button[contains(@class,'btn-success') or contains(@class,'edit') or .//i[contains(@class,'fa-edit') or contains(@class,'fa-pen')]] | //table//tbody//tr[1]//a[contains(@class,'edit')]"
            )));
            
            // Cuộn màn hình tới nút bút chì để tránh việc bị che khuất trên giao diện
            js.executeScript("arguments[0].scrollIntoView(true);", editButton);
            Thread.sleep(500);
            js.executeScript("arguments[0].click();", editButton);
            System.out.println("[SUCCESS] Đã bấm nút bút chì mở form chỉnh sửa thành công.");
            Thread.sleep(2500); // Chờ popup form hiện lên hoàn toàn

            // 2. Nhập số 666 vào ô Đơn giá chính xác dựa theo ID 'price'
            WebElement priceInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("price")));
            priceInput.clear();
            priceInput.sendKeys("666666");
            System.out.println("[SUCCESS] Đã nhập giá trị '666' vào ô đơn giá thành công.");
            Thread.sleep(1000);

            // 3. Bấm nút Lưu chính xác dựa trên thuộc tính type='submit' và text 'Lưu'
            WebElement saveButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[@type='submit' and contains(.,'Lưu')]"
            )));
            js.executeScript("arguments[0].scrollIntoView(true);", saveButton);
            Thread.sleep(500);
            js.executeScript("arguments[0].click();", saveButton);
            System.out.println("[SUCCESS] Đã bấm nút Lưu thay đổi thành công.");
            Thread.sleep(3000); // Chờ hệ thống xử lý lưu dữ liệu và đóng form

         // 4. Lấy dữ liệu từ bảng trên web và in ra console
            System.out.println("[INFO] Đang trích xuất dữ liệu bảng từ trang web xuống Console...");
            
            // Tìm tất cả các dòng dữ liệu trong bảng
            java.util.List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr"));
            
            if (rows.isEmpty()) {
                System.out.println("[RESULT] Bảng dữ liệu hiện đang trống.");
            } else {
                System.out.println("--------------------------------I/O CONSOLE DATA--------------------------------");
                int index = 1;
                for (WebElement row : rows) {
                    // Lấy toàn bộ text của từng dòng và thay thế ký tự xuống dòng bằng dấu phân cách cho đẹp
                    String rowData = row.getText().trim().replace("\n", " | ");
                    if (!rowData.isEmpty()) {
                        System.out.println("Dòng " + index + ": " + rowData);
                        index++;
                    }
                }
                System.out.println("---------------------------------------------------------------------------------");
            }
            Thread.sleep(1500);

            // 5. Bấm nút Xóa (Biểu tượng thùng rác đỏ ở dòng đầu tiên)
            WebElement deleteButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//tr[1]//button[contains(@class,'btn-danger') or contains(@class,'delete') or .//i[contains(@class,'fa-trash')]] | //table//tbody//tr[1]//a[contains(@class,'delete')]"
            )));
            js.executeScript("arguments[0].scrollIntoView(true);", deleteButton);
            Thread.sleep(500);
            js.executeScript("arguments[0].click();", deleteButton);
            System.out.println("[SUCCESS] Đã bấm nút Xóa (thùng rác).");
            
            // Xử lý hộp thoại xác nhận xóa phụ (nếu hệ thống hiển thị popup hỏi lại Yes/OK/Đồng ý)
            try {
                WebElement confirmDeleteBtn = shortWait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                    "//button[contains(.,'Đồng ý') or contains(.,'Xác nhận') or contains(.,'OK') or contains(@class,'swal2-confirm') or contains(@class,'btn-danger')]"
                )));
                confirmDeleteBtn.click();
                System.out.println("[SUCCESS] Đã xác nhận đồng ý xóa trên hộp thoại cảnh báo.");
            } catch (Exception e) {
                System.out.println("[INFO] Không phát hiện popup xác nhận phụ, hệ thống đã thực hiện xóa trực tiếp.");
            }

            Thread.sleep(3000);
            System.out.println("==================================================================");
            System.out.println("[SUCCESS] TOÀN BỘ KỊCH BẢN ĐÃ CHẠY HOÀN TẤT THÀNH CÔNG!");
            System.out.println("==================================================================\n");
            // Xử lý hộp thoại xác nhận xóa phụ (nếu hệ thống hiển thị popup hỏi lại Yes/OK/Đồng ý)
            try {
                WebElement confirmDeleteBtn = shortWait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                    "//button[contains(.,'Đồng ý') or contains(.,'Xác nhận') or contains(.,'OK') or contains(@class,'swal2-confirm') or contains(@class,'btn-danger')]"
                )));
                confirmDeleteBtn.click();
                System.out.println("[SUCCESS] Đã xác nhận đồng ý xóa trên hộp thoại cảnh báo.");
            } catch (Exception e) {
                System.out.println("[INFO] Không phát hiện popup xác nhận phụ, hệ thống đã thực hiện xóa trực tiếp.");
                
            }
            // =================================================================
            // BƯỚC CHUYỂN SANG TAB HỆ SỐ VÀ XỬ LÝ TĂNG/GIẢM THEO ĐIỀU KIỆN
            // =================================================================
            System.out.println("[INFO] Chuyển hướng sang tab 'Hệ số'...");
         
            
            // 1. Click vào tab Hệ số bằng ID chuẩn xác
            WebElement heSoTab = wait.until(ExpectedConditions.elementToBeClickable(By.id("coefficient-tab")));
            js.executeScript("arguments[0].click();", heSoTab);
            System.out.println("[SUCCESS] Đã click chọn tab 'Hệ số'.");
            Thread.sleep(2000);

            
         // 2. Chờ DOM xuất hiện icon bút chì, sau đó cuộn màn hình và dùng JS click thẳng bỏ qua check hiển thị
            System.out.println("[INFO] Đang tìm nút bút chì trên tab Hệ số...");
            
            // Dùng presenceOfElementLocated thay vì elementToBeClickable để tránh lỗi kẹt chờ hiển thị
            WebElement editHeSoBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//div[@id='coefficient']//i[contains(@class,'feather-edit')]/.."
            )));
            
            // Cuộn màn hình đưa nút bút chì vào đúng tâm nhìn của trình duyệt
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", editHeSoBtn);
            Thread.sleep(1000); // Chờ hiệu ứng cuộn hoàn tất
            
            // Dùng JavaScript click xuyên lớp giao diện
            js.executeScript("arguments[0].click();", editHeSoBtn);
            System.out.println("[SUCCESS] Đã bấm nút bút chì mở form Quản lý hệ số thành công.");
            Thread.sleep(2000);

            // =================================================================
            // XỬ LÝ FORM QUẢN LÝ HỆ SỐ (ĐỌC Ô ID 'vietnamese_coefficient' VÀ BẤM +/-)
            // =================================================================
        
            
            // 1. Định vị ô nhập liệu Hệ số tiếng Việt bằng ID chuẩn xác
            WebElement valBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("vietnamese_coefficient")));
         
            // Lấy giá trị hiện tại trong ô
            String currentValStr = valBox.getAttribute("value");
            System.out.println("[INFO] Giá trị Hệ số tiếng Việt hiện tại là: " + currentValStr);

            // Kiểm tra điều kiện và thực hiện click bằng JavaScript
            if (currentValStr.equals("1") || currentValStr.equals("1.00") || currentValStr.equals("1.0")) {
                System.out.println("[ACTION] Giá trị đang là 1 -> Tiến hành bấm nút CỘNG (+)...");
                
                // Định vị nút cộng bằng XPath chính xác tới nút up của TouchSpin
                WebElement plusBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                    "//input[@id='vietnamese_coefficient']/following-sibling::span[contains(@class,'bootstrap-touchspin-injected')]//button[contains(@class,'bootstrap-touchspin-up')]"
                )));
                
                // Dùng JavaScript click để vượt qua mọi lớp che khuất của thẻ SVG
                js.executeScript("arguments[0].click();", plusBtn);
                
            } else if (currentValStr.equals("10") || currentValStr.equals("10.00") || currentValStr.equals("10.0")) {
                System.out.println("[ACTION] Giá trị đang là 10 -> Tiến hành bấm nút TRỪ (-)...");
                
                // Định vị nút trừ bằng XPath chính xác tới nút down của TouchSpin
                WebElement minusBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                    "//input[@id='vietnamese_coefficient']/preceding-sibling::span[contains(@class,'bootstrap-touchspin-injected')]//button[contains(@class,'bootstrap-touchspin-down')]"
                )));
                
                // Dùng JavaScript click trực tiếp
                js.executeScript("arguments[0].click();", minusBtn);
                
            } else {
                System.out.println("[INFO] Giá trị hiện tại là " + currentValStr + ", không phải 1 hay 10 nên bỏ qua thay đổi.");
            }
            Thread.sleep(1500);

            // Bấm nút Lưu trên form
            WebElement saveHeSoBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//form[@id='coefficient-form']//button[@type='submit' and contains(.,'Lưu')]"
            )));
            js.executeScript("arguments[0].click();", saveHeSoBtn);
            System.out.println("[SUCCESS] Đã bấm nút Lưu thay đổi hệ số thành công.");
            Thread.sleep(3000);
            
            Thread.sleep(3000);
            System.out.println("==================================================================");
            System.out.println("[SUCCESS] TOÀN BỘ KỊCH BẢN ĐÃ CHẠY HOÀN TẤT THÀNH CÔNG!");
            System.out.println("==================================================================\n");

        } catch (Exception e) {
            System.err.println("[ERROR] Đã xảy ra lỗi trong quá trình thực thi kịch bản: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Đóng trình duyệt khi hoàn tất (có thể bỏ comment dòng dưới nếu muốn giữ cửa sổ lại xem)
             driver.quit();
        }
    }

    private static void loadConfig() {
        try {
            FileInputStream fis = new FileInputStream("config.properties");
            prop.load(fis);
            fis.close();
        } catch (IOException e) {
            // Bỏ qua nếu không dùng file cấu hình ngoài
        }
    }
}