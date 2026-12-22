
public class test_cases {

    static int passed = 0;
    static int failed = 0;

    public static void check(String testName, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + testName);
            passed++;
        } else {
            System.out.println("[FAIL] " + testName);
            failed++;
        }
    }

    public static void datatypeNcolumn() {
        {   Column column = new Column(
                "id", DataType.INTEGER, true, true
        );

            // Test constructor and getters
            check("getName", column.getName().equals("id"));
            check("getType", column.getType() == DataType.INTEGER);
            check("isRequired", column.isRequired());
            check("isUnique", column.isUnique());
            check("Empty properties", column.getProperties().isEmpty());

            // Test setters
            column.setName("student_id");
            check("setName", column.getName().equals("student_id"));

            column.setType(DataType.LONG);
            check("setType", column.getType() == DataType.LONG);

            column.setRequired(false);
            check("setRequired", !column.isRequired());

            column.setUnique(false);
            check("setUnique", !column.isUnique());

            // Test custom properties
            column.setProperties("length", 100);

            check("setProperty and getProperty",
                    Integer.valueOf(100).equals(
                            column.getProperty("length")));

            // Test case insensitivity
            check("Case insensitive property",
                    Integer.valueOf(100).equals(
                            column.getProperty("LENGTH")));

            // Test hasProperty
            check("hasProperty existing",
                    column.hasProperty("length"));

            check("hasProperty missing",
                    !column.hasProperty("default"));

            // Test updating property
            column.setProperties("LENGTH", 200);

            check("Update property",
                    Integer.valueOf(200).equals(
                            column.getProperty("length")));

            // Test getProperties
            check("getProperties",
                    column.getProperties().size() == 1);

            // Test encapsulation
            column.getProperties().clear();

            check("Properties encapsulation",
                    column.hasProperty("length"));

            // Test removeProperty
            column.removeProperty("length");

            check("removeProperty",
                    !column.hasProperty("LENGTH"));

            // Test missing property
            check("Missing property",
                    column.getProperty("length") == null);

            // Test toString
            Column id = new Column(
                    "id", DataType.INTEGER, true, true
            );

            check("toString",
                    id.toString().equals(
                            "id INTEGER REQUIRED UNIQUE {}"));

            // Test DataType enum
            check("DataType count",
                    DataType.values().length == 8);
        }
    }

    public static void main(String[] args) {
        //datatypeNcolumn
       datatypeNcolumn();
        // Test summary
        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Total  : " + (passed + failed));
        System.out.println("Passed : " + passed);
        System.out.println("Failed : " + failed);
    }
}
