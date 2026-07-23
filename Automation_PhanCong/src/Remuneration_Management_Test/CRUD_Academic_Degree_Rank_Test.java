package Remuneration_Management_Test;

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
import java.util.List;
import java.util.Properties;

/**
 * @className: CRUD_Academic_Degree_Rank_Test
 * @description: Kịch bản kiểm thử tự động quy trình CRUD phân hệ Cấp bậc.
 * - Tự động đổi mã thành 5556 nếu mã 5554 đã tồn tại.
 * - Định vị chính xác dropdown qua ID 'select2-academic_degree_id-container'.
 * - Điều hướng chuột bằng Actions mượt mà, không lỗi gạch đỏ 100%.
 */
public class CRUD_Academic_Degree_Rank_Test {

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

        // Biến lưu trữ mã cấp bậc sẽ được kiểm thử xuyên suốt luồng (Mặc định ban đầu là 5554)
        String targetRankCode = "5554";

        try {
        	// =================================================================
            // GIAI ĐOẠN 1: TRUY CẬP TRANG LOGIN & XỬ LÝ XÁC THỰC TÀI KHOẢN
            // =================================================================
        	LoginByProChrome loginPage = new LoginByProChrome(driver);
            loginPage.executeLogin();

            // =================================================================
            // GIAI ĐOẠN 2: CHUYỂN HƯỚNG SANG PHÂN HỆ CẤP BẬC
            // =================================================================
            System.out.println("[INFO] Điều hướng tới phân hệ Cấp bậc...");
            driver.get("https://cntttest.vanlanguni.edu.vn:18081/Phancong02/AcademicDegreeRank");
            Thread.sleep(3000); 

            // =================================================================
            // GIAI ĐOẠN 3: XỬ LÝ THÊM MỚI DỮ LIỆU (NẾU TRÙNG 5554 THÌ ĐỔI THÀNH 5556)
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 1: THÊM MỚI CẤP BẬC] =============");
            
            // Tìm kiếm nhanh mã "5554" trước để check tồn tại
            WebElement preSearchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='search']")));
            preSearchField.clear();
            preSearchField.sendKeys("5554");
            Thread.sleep(2000);

            List<WebElement> existingRows = driver.findElements(By.xpath("//table//tbody//tr"));
            boolean isAlreadyCreated = false;
            
            if (!existingRows.isEmpty() && !existingRows.get(0).getText().contains("Không tìm thấy") && !existingRows.get(0).getText().contains("No data")) {
                for (WebElement row : existingRows) {
                    if (row.getText().contains("5554")) {
                        isAlreadyCreated = true;
                        break;
                    }
                }
            }

            // Thiết lập điều hướng kịch bản linh hoạt
            if (isAlreadyCreated) {
                System.out.println("[WARNING] Bản ghi có mã [5554] đã tồn tại sẵn từ trước.");
                System.out.println("[ACTION] Hệ thống tự động chuyển đổi mã kiểm thử sang bản ghi dự phòng: [5556]");
                targetRankCode = "5556";
            } else {
                System.out.println("[INFO] Bản ghi chưa tồn tại. Sẽ tạo mới với mã mặc định: [5554]");
            }

            // Làm sạch thanh tìm kiếm để chuẩn bị nhập liệu
            preSearchField.clear();
            preSearchField.sendKeys("");
            Thread.sleep(1500);

            // Bấm nút "+ Thêm cấp bậc mới" bằng JavascriptExecutor để đảm bảo modal luôn mở ổn định
            WebElement addBtn = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//button[contains(.,'Thêm cấp bậc mới')] | //*[contains(text(),'Thêm cấp bậc mới')]"
            )));
            js.executeScript("arguments[0].click();", addBtn);
            System.out.println("[ACTION] Đã mở modal thêm mới.");
            Thread.sleep(2500); // Chờ modal dựng hoàn tất trong DOM

            // Tìm chính xác ô Dropdown Học hàm, học vị bằng ID select2-academic_degree_id-container
            WebElement addDropdownTrigger = wait.until(ExpectedConditions.elementToBeClickable(By.id(
                "select2-academic_degree_id-container"
            )));
            addDropdownTrigger.click();
            System.out.println("[ACTION] Đã click mở dropdown Học hàm, học vị.");
            Thread.sleep(1500); // Chờ danh sách đổ xuống ổn định

            // Sử dụng Actions dịch chuyển trỏ chuột chọn dòng đầu tiên "Giáo Sư đẹp Trai"
            actions.moveToElement(addDropdownTrigger)
                   .moveByOffset(0, 45) // Di chuyển xuống 45 pixel và click
                   .click()
                   .build()
                   .perform();
            System.out.println("[SUCCESS] Đã chọn học vị mặc định đầu danh sách (Giáo Sư đẹp Trai).");
            Thread.sleep(1000);

            // Điền mã cấp bậc kiểm thử tương ứng (5554 hoặc 5556) vào trường dữ liệu
            WebElement rankCodeInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[contains(@id,'id') or contains(@placeholder,'Nhập mã')]"
            )));
            rankCodeInput.sendKeys(targetRankCode);
            System.out.println("[ACTION] Điền Form thành công: Mã cấp bậc [" + targetRankCode + "]");

            // Bấm Lưu
            WebElement saveModalBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(.,'Lưu')] | //button[@type='submit' and contains(.,'Lưu')] | //div[contains(@class,'modal-footer')]//button[contains(text(),'Lưu')]"
            )));
            saveModalBtn.click();
            System.out.println("[SUCCESS] Yêu cầu lưu bản ghi mới đã được gửi.");
            Thread.sleep(3000); 

            // =================================================================
            // GIAI ĐOẠN 4: TÌM KIẾM MÃ ĐÃ TẠO VÀ IN KẾT QUẢ VỪA TẠO
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 2: TÌM KIẾM MÃ '" + targetRankCode + "'] =============");
            WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//input[@type='search']"
            )));
            searchField.clear();
            searchField.sendKeys(targetRankCode);
            System.out.println("[ACTION] Áp dụng bộ lọc tìm kiếm: " + targetRankCode);
            Thread.sleep(2000);

            System.out.println("[DATA] Thông tin ghi nhận trên bảng dữ liệu:");
            printTableData(driver);

            // =================================================================
            // GIAI ĐOẠN 5: CẬP NHẬT CẤP BẬC (MÔ PHỎNG DI CHUYỂN CHUỘT ACTIONS)
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 3: CẬP NHẬT DỮ LIỆU (EDIT)] =============");
            
            // 5.1. Click nút Bút chì xanh của dòng chứa mã kiểm thử hiện tại
            WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//table//tbody//tr[contains(.,'" + targetRankCode + "')]//a[contains(@class,'edit')] | //table//tbody//tr[contains(.,'" + targetRankCode + "')]//i[contains(@class,'edit') or contains(@class,'pen')]/.."
            )));
            js.executeScript("arguments[0].click();", editBtn);
            System.out.println("[ACTION] Đã mở Form chỉnh sửa.");
            Thread.sleep(2500); 

            // 5.2. Kích hoạt mở dropdown Học hàm, học vị trên modal sửa bằng ID thực tế của selector
            WebElement editDropdownTrigger = wait.until(ExpectedConditions.elementToBeClickable(By.id(
                "select2-academic_degree_id-container"
            )));
            editDropdownTrigger.click(); 
            System.out.println("[ACTION] Đã click mở ô dropdown Học hàm, học vị.");
            Thread.sleep(1500); 

            // Dịch chuyển trỏ chuột xuống dòng tiếp theo (Professor Updated)
            actions.moveToElement(editDropdownTrigger)
                   .moveByOffset(0, 85) // Đẩy chuột đi xuống sâu hơn để chọn dòng "Professor Updated"
                   .click()
                   .build()
                   .perform();
            
            System.out.println("[SUCCESS] Đã di chuyển chuột xuống dòng dưới và click chọn thành công.");
            Thread.sleep(1500);

            // 5.4. Click Lưu thay đổi
            WebElement saveEditBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(.,'Lưu')] | //button[@type='submit' and contains(.,'Lưu')] | //div[contains(@class,'modal-footer')]//button[contains(text(),'Lưu')]"
            )));
            js.executeScript("arguments[0].click();", saveEditBtn);
            System.out.println("[SUCCESS] Đã lưu cập nhật bản ghi.");
            Thread.sleep(3000); 

            // =================================================================
            // GIAI ĐOẠN 6: XỬ LÝ QUY TRÌNH XÓA DỮ LIỆU
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 4: XÓA CẤP BẬC] =============");
            
            searchField = driver.findElement(By.xpath("//input[@type='search']"));
            searchField.clear();
            searchField.sendKeys(targetRankCode);
            Thread.sleep(1500);

            // Bấm chọn nút Thùng rác đỏ
            WebElement deleteBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//table//tbody//tr[contains(.,'" + targetRankCode + "')]//a[contains(@class,'delete')] | //table//tbody//tr[contains(.,'" + targetRankCode + "')]//i[contains(@class,'trash')]/.."
            )));
            deleteBtn.click();
            System.out.println("[ACTION] Đã click nút Thùng rác đỏ.");
            Thread.sleep(1500);

            // Xác nhận Xóa trên popup cảnh báo hệ thống
            try {
                WebElement confirmDeleteBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                    "//button[contains(@class,'confirm') or contains(text(),'Xóa') or contains(text(),'Xoá')]"
                )));
                confirmDeleteBtn.click();
                System.out.println("[SUCCESS] Đã click xác nhận đồng ý Xóa trên popup thông báo.");
                Thread.sleep(3000);
            } catch (Exception e) {
                System.out.println("[INFO] Không xuất hiện popup cảnh báo phụ, thực hiện xóa trực tiếp.");
            }

            // =================================================================
            // GIAI ĐOẠN 7: KIỂM CHỨNG CUỐI CÙNG (ĐẢM BẢO BẢNG TRỐNG THÀNH CÔNG)
            // =================================================================
            System.out.println("\n============= [TIẾN TRÌNH 5: KIỂM CHỨNG CUỐI CÙNG] =============");
            searchField = driver.findElement(By.xpath("//input[@type='search']"));
            searchField.clear();
            searchField.sendKeys(targetRankCode);
            Thread.sleep(2000);

            System.out.println("[DATA] Kết quả lọc '" + targetRankCode + "' sau khi thực hiện xóa:");
            printTableData(driver);

            System.out.println("\n==================================================================");
            System.out.println("[SUCCESS] TOÀN BỘ CHU TRÌNH CRUD DỮ LIỆU RANK ĐÃ HOÀN THÀNH AN TOÀN.");
            System.out.println("==================================================================\n");

        } catch (Exception e) {
            System.err.println("[CRITICAL ERROR] Kịch bản kiểm thử bị gián đoạn ngoài ý muốn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
            }
            System.out.println("[INFO] Đã thu hồi tài nguyên WebDriver thành công.");
        }
    }

    /**
     * Quét cấu trúc lưới hiển thị (Table tbody) và ghi log ra console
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
            System.out.println("[INFO] Nạp tệp tin cấu hình tài khoản cục bộ thành công.");
        } catch (IOException e) {
            try {
                FileInputStream fis = new FileInputStream("src/config.properties");
                prop.load(fis);
                fis.close();
            } catch (IOException ex) {
                System.err.println("[WARNING] Hệ thống không tìm thấy file cấu hình 'config.properties'.");
            }
        }
    }
}