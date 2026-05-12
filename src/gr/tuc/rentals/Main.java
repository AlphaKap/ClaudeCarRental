package gr.tuc.rentals;

import gr.tuc.rentals.cli.CLI;
import gr.tuc.rentals.managers.*;
import gr.tuc.rentals.storage.StorageManager;

public class Main {

    public static void main(String[] args) {
        StorageManager storageManager = new StorageManager();

        UserManager     userManager     = new UserManager(storageManager);
        VehicleManager  vehicleManager  = new VehicleManager(storageManager);
        StatementManager statementManager = new StatementManager(storageManager);
        TransactionManager transactionManager = new TransactionManager(statementManager);
        ContractManager contractManager = new ContractManager(vehicleManager, transactionManager, storageManager);
        RequestProcessor requestProcessor = new RequestProcessor(
                userManager, vehicleManager, contractManager, transactionManager, storageManager);

        // Load persisted data
        userManager.load();
        vehicleManager.load();
        contractManager.load(userManager);
        statementManager.loadAllStatements(userManager.getAllCustomers());

        // Start CLI
        CLI cli = new CLI(userManager, vehicleManager, contractManager,
                transactionManager, statementManager, requestProcessor);
        cli.start();

        // Save on exit
        userManager.save();
        vehicleManager.save();
        contractManager.save();
    }
}
