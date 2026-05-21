import java.io.*;
import java.util.*;

public class MiniDBMS {

    // TWO DATABASES

    static ArrayList<HashMap<String, String>> database1 =
            new ArrayList<>();

    static ArrayList<HashMap<String, String>> database2 =
            new ArrayList<>();

    static Scanner sc = new Scanner(System.in);

    // LOAD FOLDER DATA

    static void loadFolder(
            String folderInput,
            ArrayList<HashMap<String, String>> database) {

        try {

            String actualFolderName = "";

            File currentDir = new File(".");

            File[] folders = currentDir.listFiles();

            // Find matching folder
            for (File f : folders) {

                if (f.isDirectory()) {

                    String folderName =
                            f.getName().toLowerCase();

                    String userInput =
                            folderInput.toLowerCase();

                    if (folderName.contains(userInput)) {

                        actualFolderName = f.getName();

                        break;
                    }
                }
            }

            if (actualFolderName.equals("")) {

                System.out.println(
                        "\nFolder Not Found!");

                return;
            }

            File outerFolder =
                    new File(actualFolderName);

            File[] innerFiles =
                    outerFolder.listFiles();

            // Read inner folder
            for (File inner : innerFiles) {

                if (inner.isDirectory()) {

                    File[] files =
                            inner.listFiles();

                    // Read all txt files
                    for (File file : files) {

                        if (file.isFile()) {

                            BufferedReader br =
                                    new BufferedReader(
                                            new FileReader(file));

                            String line;

                            HashMap<String, String> record =
                                    new HashMap<>();

                            while ((line = br.readLine()) != null) {

                                line = line.trim();

                                // Remove commas
                                line = line.replace(",", "");

                                // Split using :
                                String parts[] =
                                        line.split(":");

                                if (parts.length == 2) {

                                    String key =
                                            parts[0].trim();

                                    String value =
                                            parts[1].trim();

                                    record.put(key, value);
                                }
                            }

                            if (!record.isEmpty()) {

                                database.add(record);
                            }

                            br.close();
                        }
                    }
                }
            }

            System.out.println(
                    "\nFolder Loaded Successfully!");

            System.out.println(
                    "Total Records Loaded: "
                            + database.size());

        } catch (Exception e) {

            System.out.println(
                    "\nError Loading Folder!");
        }
    }

    // DISPLAY RECORDS

    static void displayRecords(
            ArrayList<HashMap<String, String>> database) {

        if (database.isEmpty()) {

            System.out.println(
                    "\nNo Records Found!");

            return;
        }

        System.out.println(
                "\n===== RECORDS =====");

        for (int i = 0; i < database.size(); i++) {

            System.out.println(
                    "\nRecord " + (i + 1));

            HashMap<String, String> record =
                    database.get(i);

            for (String key : record.keySet()) {

                System.out.println(
                        key + " : "
                                + record.get(key));
            }
        }
    }

    // SAVE DATABASE TO FOLDER

    static void saveDatabaseToFolder(
            ArrayList<HashMap<String, String>> database,
            String folderName) {

        try {

            String actualFolderName = "";

            File currentDir = new File(".");

            File[] folders = currentDir.listFiles();

            // Find matching folder
            for (File f : folders) {

                if (f.isDirectory()) {

                    if (f.getName()
                            .toLowerCase()
                            .contains(folderName.toLowerCase())) {

                        actualFolderName = f.getName();

                        break;
                    }
                }
            }

            File outerFolder =
                    new File(actualFolderName);

            File[] innerFiles =
                    outerFolder.listFiles();

            File innerFolder = null;

            for (File f : innerFiles) {

                if (f.isDirectory()) {

                    innerFolder = f;

                    break;
                }
            }

            if (innerFolder == null) {

                System.out.println(
                        "\nInner Folder Not Found!");

                return;
            }

            // Delete old files
            File[] oldFiles =
                    innerFolder.listFiles();

            for (File file : oldFiles) {

                file.delete();
            }

            // Create updated files
            for (int i = 0; i < database.size(); i++) {

                FileWriter fw =
                        new FileWriter(
                                innerFolder
                                        + "/"
                                        + i
                                        + ".txt");

                HashMap<String, String> record =
                        database.get(i);

                for (String key : record.keySet()) {

                    fw.write(
                            key
                                    + ":"
                                    + record.get(key)
                                    + ",\n");
                }

                fw.close();
            }

            System.out.println(
                    "\nChanges Saved Permanently!");

        } catch (Exception e) {

            System.out.println(
                    "\nError Saving Database!");
        }
    }

    // MAKE CHANGE FUNCTION

    static void makeChange(
            ArrayList<HashMap<String, String>> database,
            String folderName) {

        System.out.println(
                "\nDo you want to save changes permanently?");

        System.out.println("1. Yes");
        System.out.println("2. No");

        System.out.print("Enter Choice: ");

        int choice =
                sc.nextInt();

        sc.nextLine();

        if (choice == 1) {

            saveDatabaseToFolder(
                    database,
                    folderName);
        }

        else {

            System.out.println(
                    "\nChanges kept only in RAM!");
        }
    }

    // INSERT RECORD

    static void insertRecord(
            ArrayList<HashMap<String, String>> database,
            String folderName) {

        HashMap<String, String> newRecord =
                new HashMap<>();

        System.out.print(
                "\nHow many fields? ");

        int n =
                sc.nextInt();

        sc.nextLine();

        for (int i = 0; i < n; i++) {

            System.out.print(
                    "Enter Header: ");

            String key =
                    sc.nextLine();

            System.out.print(
                    "Enter Value: ");

            String value =
                    sc.nextLine();

            newRecord.put(key, value);
        }

        database.add(newRecord);

        System.out.println(
                "\nRecord Inserted!");

        makeChange(database, folderName);
    }

    // DELETE RECORD

    static void deleteRecord(
            ArrayList<HashMap<String, String>> database,
            String folderName) {

        System.out.print(
                "\nEnter Header: ");

        String header =
                sc.nextLine();

        System.out.print(
                "Enter Value: ");

        String value =
                sc.nextLine();

        boolean found = false;

        for (int i = 0; i < database.size(); i++) {

            HashMap<String, String> record =
                    database.get(i);

            if (record.containsKey(header)
                    &&
                    record.get(header).equals(value)) {

                database.remove(i);

                found = true;

                System.out.println(
                        "\nRecord Deleted!");

                makeChange(database, folderName);

                break;
            }
        }

        if (!found) {

            System.out.println(
                    "\nRecord Not Found!");
        }
    }

    // UPDATE RECORD
    
    static void updateRecord(
            ArrayList<HashMap<String, String>> database,
            String folderName) {

        System.out.print(
                "\nEnter Search Header: ");

        String searchHeader =
                sc.nextLine();

        System.out.print(
                "Enter Search Value: ");

        String searchValue =
                sc.nextLine();

        boolean found = false;

        for (HashMap<String, String> record : database) {

            if (record.containsKey(searchHeader)
                    &&
                    record.get(searchHeader)
                            .equals(searchValue)) {

                System.out.print(
                        "Enter Header To Update: ");

                String updateHeader =
                        sc.nextLine();

                System.out.print(
                        "Enter New Value: ");

                String newValue =
                        sc.nextLine();

                record.put(updateHeader,
                        newValue);

                found = true;

                System.out.println(
                        "\nRecord Updated!");

                makeChange(database, folderName);

                break;
            }
        }

        if (!found) {

            System.out.println(
                    "\nRecord Not Found!");
        }
    }

    // SORT RECORDS

    static void sortRecords(
            ArrayList<HashMap<String, String>> database,
            String folderName) {

        System.out.print(
                "\nEnter Header For Sorting: ");

        String header =
                sc.nextLine();

        Collections.sort(database,
                (a, b) ->
                        a.getOrDefault(header, "")
                                .compareTo(
                                        b.getOrDefault(header, "")));

        System.out.println(
                "\nRecords Sorted!");

        makeChange(database, folderName);
    }

    // SIMPLE QUERY

    static void runQuery(
            ArrayList<HashMap<String, String>> database) {

        System.out.println(
                "\nExample Query:");

        System.out.println(
                "SELECT Name WHERE RollNo=250231018");

        String query =
                sc.nextLine();

        try {

            String parts[] =
                    query.split("WHERE");

            String selectPart =
                    parts[0]
                            .replace("SELECT", "")
                            .trim();

            String wherePart =
                    parts[1].trim();

            String condition[] =
                    wherePart.split("=");

            String whereHeader =
                    condition[0].trim();

            String whereValue =
                    condition[1].trim();

            boolean found = false;

            System.out.println(
                    "\n===== QUERY RESULT =====");

            for (HashMap<String, String> record
                    : database) {

                if (record.containsKey(whereHeader)
                        &&
                        record.get(whereHeader)
                                .equals(whereValue)) {

                    System.out.println(
                            selectPart
                                    + " : "
                                    + record.get(selectPart));

                    found = true;
                }
            }

            if (!found) {

                System.out.println(
                        "No Matching Record!");
            }

        } catch (Exception e) {

            System.out.println(
                    "\nInvalid Query!");
        }
    }

    // INNER JOIN

    static void innerJoin() {

        System.out.println(
                "\n===== INNER JOIN =====");

        boolean found = false;

        for (HashMap<String, String> r1 : database1) {

            for (HashMap<String, String> r2 : database2) {

                if (r1.containsKey("RollNo")
                        &&
                        r2.containsKey("RollNo")
                        &&
                        r1.get("RollNo")
                                .equals(r2.get("RollNo"))) {

                    found = true;

                    HashMap<String, String> joined =
                            new HashMap<>();

                    joined.putAll(r1);

                    joined.putAll(r2);

                    for (String key : joined.keySet()) {

                        System.out.println(
                                key + " : "
                                        + joined.get(key));
                    }

                    System.out.println();
                }
            }
        }

        if (!found) {

            System.out.println(
                    "No Matching Records!");
        }
    }

    // FULL OUTER JOIN

    static void fullOuterJoin() {

        System.out.println(
                "\n===== FULL OUTER JOIN =====");

        HashSet<String> matched =
                new HashSet<>();

        // INNER + LEFT PART
        for (HashMap<String, String> r1 : database1) {

            boolean found = false;

            for (HashMap<String, String> r2 : database2) {

                if (r1.containsKey("RollNo")
                        &&
                        r2.containsKey("RollNo")
                        &&
                        r1.get("RollNo")
                                .equals(r2.get("RollNo"))) {

                    found = true;

                    matched.add(r2.get("RollNo"));

                    HashMap<String, String> joined =
                            new HashMap<>();

                    joined.putAll(r1);

                    joined.putAll(r2);

                    for (String key : joined.keySet()) {

                        System.out.println(
                                key + " : "
                                        + joined.get(key));
                    }

                    System.out.println();
                }
            }

            // Left unmatched
            if (!found) {

                for (String key : r1.keySet()) {

                    System.out.println(
                            key + " : "
                                    + r1.get(key));
                }

                System.out.println(
                        "RIGHT TABLE DATA : NULL");

                System.out.println();
            }
        }

        // Right unmatched
        for (HashMap<String, String> r2 : database2) {

            String roll =
                    r2.get("RollNo");

            if (!matched.contains(roll)) {

                System.out.println(
                        "LEFT TABLE DATA : NULL");

                for (String key : r2.keySet()) {

                    System.out.println(
                            key + " : "
                                    + r2.get(key));
                }

                System.out.println();
            }
        }
    }

    // EXECUTION TIME

    static void executionTime(
            ArrayList<HashMap<String, String>> database) {

        long start =
                System.nanoTime();

        displayRecords(database);

        long end =
                System.nanoTime();

        System.out.println(
                "\nExecution Time = "
                        + (end - start)
                        + " nanoseconds");
    }

    // SELECT DATABASE

    static ArrayList<HashMap<String, String>>
    selectDatabase() {

        System.out.println(
                "\nSelect Table");

        System.out.println(
                "1. MCASampleData1");

        System.out.println(
                "2. MCASampleData2");

        System.out.print(
                "Enter Choice: ");

        int choice =
                sc.nextInt();

        sc.nextLine();

        if (choice == 1) {

            return database1;
        }

        return database2;
    }

    // GET FOLDER NAME

    static String getFolderName() {

        System.out.println(
                "\nSelect Folder");

        System.out.println(
                "1. MCASampleData1");

        System.out.println(
                "2. MCASampleData2");

        System.out.print(
                "Enter Choice: ");

        int choice =
                sc.nextInt();

        sc.nextLine();

        if (choice == 1) {

            return "MCASampleData1";
        }

        return "MCASampleData2";
    }

    // MAIN FUNCTION
    
    public static void main(String[] args) {

        System.out.println(
                "===== MINI DBMS =====");

        // Load Table 1
        System.out.print(
                "\nEnter First Folder: ");

        String folder1 =
                sc.nextLine();

        loadFolder(folder1, database1);

        // Load Table 2
        System.out.print(
                "\nEnter Second Folder: ");

        String folder2 =
                sc.nextLine();

        loadFolder(folder2, database2);

        // MENU
        while (true) {

            System.out.println(
                    "\n===== MENU =====");

            System.out.println(
                    "1. Display Records");

            System.out.println(
                    "2. Insert Record");

            System.out.println(
                    "3. Delete Record");

            System.out.println(
                    "4. Update Record");

            System.out.println(
                    "5. Sort Records");

            System.out.println(
                    "6. Run Query");

            System.out.println(
                    "7. Inner Join");

            System.out.println(
                    "8. Full Outer Join");

            System.out.println(
                    "9. Execution Time");

            System.out.println(
                    "10. Exit");

            System.out.print(
                    "\nEnter Choice: ");

            int choice =
                    sc.nextInt();

            sc.nextLine();

            switch (choice) {

                case 1:

                    displayRecords(
                            selectDatabase());

                    break;

                case 2:

                    ArrayList<HashMap<String, String>>
                            insertDB =
                            selectDatabase();

                    String insertFolder =
                            getFolderName();

                    insertRecord(
                            insertDB,
                            insertFolder);

                    break;

                case 3:

                    ArrayList<HashMap<String, String>>
                            deleteDB =
                            selectDatabase();

                    String deleteFolder =
                            getFolderName();

                    deleteRecord(
                            deleteDB,
                            deleteFolder);

                    break;

                case 4:

                    ArrayList<HashMap<String, String>>
                            updateDB =
                            selectDatabase();

                    String updateFolder =
                            getFolderName();

                    updateRecord(
                            updateDB,
                            updateFolder);

                    break;

                case 5:

                    ArrayList<HashMap<String, String>>
                            sortDB =
                            selectDatabase();

                    String sortFolder =
                            getFolderName();

                    sortRecords(
                            sortDB,
                            sortFolder);

                    break;

                case 6:

                    runQuery(
                            selectDatabase());

                    break;

                case 7:

                    innerJoin();

                    break;

                case 8:

                    fullOuterJoin();

                    break;

                case 9:

                    executionTime(
                            selectDatabase());

                    break;

                case 10:

                    System.out.println(
                            "\nExiting...");

                    System.exit(0);

                default:

                    System.out.println(
                            "\nInvalid Choice!");
            }
        }
    }
}
