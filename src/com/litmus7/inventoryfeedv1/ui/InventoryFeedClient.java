package com.litmus7.inventoryfeedv1.ui;

import com.litmus7.inventoryfeedv1.constants.ApplicationStatusCodes;
import com.litmus7.inventoryfeedv1.controller.InventoryFeedController;
import com.litmus7.inventoryfeedv1.dto.Response;

public class InventoryFeedClient {
    public static void main(String[] args) {
        String rootFolder = "inventory-feed";
        InventoryFeedController controller = new InventoryFeedController();
        Response<Integer> response = controller.writeCsvFilestoDB(rootFolder);

        int statusCode = response.getStatusCode();
        Integer processedCount = response.getData();

        if (statusCode == ApplicationStatusCodes.SUCCESS) {
            System.out.println("All files processed successfully.");
            System.out.println("No. of files processed successfully: " + processedCount);
        } else if (statusCode == ApplicationStatusCodes.PARTIAL_SUCCESS) {
            System.out.println("Partial Success: Some files processed, some failed.");
            System.out.println("No. of files processed successfully: " + processedCount);
        } else if (statusCode == ApplicationStatusCodes.FAILURE) {
            System.out.println("Failure: No files processed successfully.");
            System.out.println("No. of files processed successfully: " + processedCount);
        } else {
            System.out.println("Unknown status code returned: " + statusCode);
        }
    }
}
