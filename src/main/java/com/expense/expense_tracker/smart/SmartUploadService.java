package com.expense.expense_tracker.smart;

import com.expense.expense_tracker.category.Category;
import com.expense.expense_tracker.category.CategoryRepository;
import com.expense.expense_tracker.user.User;
import com.expense.expense_tracker.user.UserRepository;
import com.expense.expense_tracker.user.UserResponse;
import com.expense.expense_tracker.user.account.Account;
import com.expense.expense_tracker.user.account.AccountRepository;
import com.expense.expense_tracker.vo.AIUploadResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Table;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpEntity;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static org.apache.poi.ss.formula.DataValidationEvaluator.ValidationEnum.FORMULA;

@Service
public class SmartUploadService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AIUploadProcessor aiUploadProcessor;

    @Value("${google.gemini.credentials.secretKey}")
    private String GEMINI_API_KEY;

    List<String> allowedExcelMimeTypes = Arrays.asList(
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    public SmartUploadResponse extractTransactions(MultipartFile file,Long accountId) throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Optional<User> user1 = userRepository.findByEmail(userDetails.getUsername());

        if(user1.isEmpty()){
            return SmartUploadResponse.builder().success(false).message("User not found").build();
        }

        User user = user1.get();

        Optional<Account> resp = accountRepository.findById(accountId);

        if(resp.isEmpty()){
            return SmartUploadResponse.builder().message("Account not found").success(false).build();
        }

        Account account= resp.get();

        List<Category> categories = categoryRepository.findByUser(user);

        List<String> categoryNames = categories.stream()
                .map(Category::getName)
                .collect(Collectors.toList());

        System.out.println(categoryNames);

        // Encode file to Base64
        String encodedFile = null;

        // Determine file type and handle accordingly
        String fileType = file.getContentType();

        if (fileType.equals("application/pdf") || fileType.startsWith("image/")) {
            // Handle as Base64 encoding
            encodedFile = encodeFileToBase64(file);
        } else if (allowedExcelMimeTypes.contains(fileType)) {
            // Handle Excel file
            InputStream fileInputStream = file.getInputStream();
            String excelData = convertExcelToCsv(fileInputStream,fileType);
            encodedFile = Base64.getEncoder().encodeToString(excelData.getBytes());
            fileType = "text/csv";
        } else {
            return SmartUploadResponse.builder()
                    .success(false)
                    .message("Unsupported file type")
                    .build();
        }

        // Set up the RestTemplate and request headers
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("Content-Type", "application/json");


        String prompt = buildPrompt(categoryNames);

        String requestBody = String.format(
                "{\"contents\": [{" +
                        "\"parts\": [{" +
                        "\"text\": \"%s\" }, { " +
                        "\"inline_data\": {" +
                        "\"mime_type\": \"%s\", " +
                        "\"data\": \"%s\"" +
                        "}}]}], " +
                        "\"generationConfig\": {" +
                        "\"response_mime_type\": \"application/json\", " +
                        "\"response_schema\": {" +
                        "\"type\": \"OBJECT\", " +
                        "\"properties\": {" +
                        "\"categories\": {" +
                        "\"type\": \"ARRAY\", " +
                        "\"items\": {" +
                        "\"type\": \"OBJECT\", " +
                        "\"properties\": {" +
                        "\"name\": {\"type\": \"STRING\"}, " +
                        "\"icon\": {\"type\": \"STRING\"}" +
                        "}" +
                        "}}, " +
                        "\"transactionColumns\": {" +
                        "\"type\": \"ARRAY\", " +
                        "\"items\": {" +
                        "\"type\": \"STRING\"" +
                        "}}, " +
                        "\"incomes\": {" +
                        "\"type\": \"ARRAY\", " +
                        "\"items\": {" +
                        "\"type\": \"OBJECT\", " +
                        "\"properties\": {" +
                        "\"amount\": {\"type\": \"NUMBER\"}, " +
                        "\"category\": {\"type\": \"STRING\"}, " +
                        "\"notes\": {\"type\": \"STRING\"}," +
                        "\"date\": {\"type\": \"STRING\"}" +
                        "}" +
                        "}}, " +
                        "\"expenses\": {" +
                        "\"type\": \"ARRAY\", " +
                        "\"items\": {" +
                        "\"type\": \"OBJECT\", " +
                        "\"properties\": {" +
                        "\"amount\": {\"type\": \"NUMBER\"}, " +
                        "\"category\": {\"type\": \"STRING\"}, " +
                        "\"notes\": {\"type\": \"STRING\"}," +
                        "\"date\": {\"type\": \"STRING\"}" +
                        "}" +
                        "}}" +
                        "}" +
                        "}" +
                        "}" +
                        "}", prompt, fileType, encodedFile);



        // Make the POST request
        HttpEntity<String> entity = new HttpEntity<>(requestBody, httpHeaders);
        String baseUrl = "https://generativelanguage.googleapis.com"; // Replace with actual base URL
        String geminiModel = "gemini-1.5-flash-002";  // Replace with actual model ID
        String url = String.format("%s/v1beta/models/%s:generateContent?key=%s", baseUrl, geminiModel,GEMINI_API_KEY);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        ObjectMapper objectMapper = new ObjectMapper();

        JsonNode rootNode = objectMapper.readTree(response.getBody());

        // Directly get the text value from candidates[0].content.parts[0].text
        String extractedText = rootNode.path("candidates")
                .get(0)
                .path("content")
                .path("parts")
                .get(0)
                .path("text")
                .asText();

        AIUploadResponse aiUploadResponse = mapToAIUploadResponse(extractedText);

        // Log the mapped response (for verification)
        System.out.println("Mapped AIUploadResponse: " + aiUploadResponse);

        assert aiUploadResponse != null;
        SmartUploadResponse smartUploadResponse = aiUploadProcessor.processAIUploadResponse(aiUploadResponse, categoryNames, user, account);

        return smartUploadResponse;
    }

    private String encodeFileToBase64(MultipartFile file) {
        try {
            return Base64.getEncoder().encodeToString(file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("Error encoding file to Base64", e);
        }
    }

    private String buildPrompt(List<String> allCategories) {
        String promptText = "Identify the debit and credit columns in the dataset. The debit column represents expenses, and the credit column represents income. Any withdrawal transaction should be treated as a debit (expense), while a deposit transaction should be treated as a credit (income). The closing balance should not be used for debit or credit categorization strictly. The amounts for the transactions should strictly come from the debit or credit columns, not from the closing balance field.\\n\\nNext, classify each transaction into one of the following categories based on the description:\\n\\n%s\\n\\nIf the transaction description does not clearly fit into one of these categories, label it as Miscellaneous. If a new category is identified that better describes the transaction, add it to the categories list. Newly added categories should be meaningful and self-explanatory and strictly include an appropriate Ant Design icon found in expo vector icons for the found category. Log date of each transaction in expected ISO 8601 format (yyyy-MM-dd) .Create two arrays for organizing the data:\\n\\nIncomes: This array should include all transactions that are classified as income, either from the credit column or deposit transactions.\\nExpenses: This array should include all transactions that are classified as expenses, either from the debit column or withdrawal transactions.\\nFor each transaction, use the values in the debit and credit columns to determine whether it is income or expense. The amount for the transaction should strictly be taken from the debit or credit fields. If there is any unclear or missing information, set all keys to null. If the transaction description cannot be categorized clearly, classify it as Miscellaneous.";
        // Return the JSON-formatted string
        return String.format(promptText,allCategories);
    }


    private AIUploadResponse mapToAIUploadResponse(String extractedText) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();

            // Assuming the extractedText is in JSON format for incomes, expenses, and categories
            JsonNode textNode = objectMapper.readTree(extractedText);

            // Parse incomes using builder
            List<AIUploadResponse.Income> incomes = new ArrayList<>();
            JsonNode incomesNode = textNode.path("incomes");
            if (incomesNode.isArray()) {
                for (JsonNode incomeNode : incomesNode) {
                    AIUploadResponse.Income income = AIUploadResponse.Income.builder()
                            .amount(incomeNode.path("amount").asDouble())
                            .category(incomeNode.path("category").asText())
                            .notes(incomeNode.path("notes").asText())
                            .date(java.sql.Date.valueOf(LocalDate.parse((incomeNode.path("date").asText()))))
                            .build();
                    incomes.add(income);
                }
            }

            // Parse expenses using builder
            List<AIUploadResponse.Expense> expenses = new ArrayList<>();
            JsonNode expensesNode = textNode.path("expenses");
            if (expensesNode.isArray()) {
                for (JsonNode expenseNode : expensesNode) {
                    AIUploadResponse.Expense expense = AIUploadResponse.Expense.builder()
                            .amount(expenseNode.path("amount").asDouble())
                            .category(expenseNode.path("category").asText())
                            .notes(expenseNode.path("notes").asText())
                            .date(java.sql.Date.valueOf(LocalDate.parse((expenseNode.path("date").asText()))))
                            .build();
                    expenses.add(expense);
                }
            }

            // Parse categories
            List<AIUploadResponse.Category> categories = new ArrayList<>();
            JsonNode categoriesNode = textNode.path("categories");
            if (categoriesNode.isArray()) {
                for (JsonNode categoryNode : categoriesNode) {
                    AIUploadResponse.Category category = AIUploadResponse.Category.builder()
                            .icon(categoryNode.path("icon").asText())
                            .name(categoryNode.path("name").asText())
                            .build();
                    categories.add(category);
                }
            }

            // Create and return the AIUploadResponse object using the builder
            return AIUploadResponse.builder()
                    .incomes(incomes)
                    .expenses(expenses)
                    .categories(categories)
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return null; // Handle exception appropriately
        }
    }


    private String convertExcelToCsv(InputStream excelInputStream, String fileType) throws IOException {
        Workbook workbook;

        // Determine workbook type based on fileType
        if (fileType.equalsIgnoreCase("application/vnd.ms-excel")) {
            workbook = new HSSFWorkbook(excelInputStream); // For .xls files
        } else if (fileType.equalsIgnoreCase("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) {
            workbook = new XSSFWorkbook(excelInputStream); // For .xlsx files
        } else {
            throw new IllegalArgumentException("Unsupported file type");
        }

        // Process workbook to CSV format
        StringBuilder csvBuilder = new StringBuilder();
        for (Sheet sheet : workbook) {
            for (Row row : sheet) {
                for (Cell cell : row) {
                    String cellValue = getCellValue(cell);
                    csvBuilder.append(cellValue).append(",");
                }
                // Remove trailing comma and add newline
                csvBuilder.setLength(csvBuilder.length() - 1);
                csvBuilder.append("\n");
            }
        }
        workbook.close();
        return csvBuilder.toString();
    }

    // Helper method to extract the cell value as a String
    private String getCellValue(Cell cell) {
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }

}
