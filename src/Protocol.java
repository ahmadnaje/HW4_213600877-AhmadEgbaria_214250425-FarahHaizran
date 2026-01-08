public class Protocol {
    // Commands
    public static final String CMD_ORDER = "ORDER";
    public static final String CMD_DISCONNECT = "DISCONNECT";
    public static final String CMD_RES = "RES";

    // Response codes
    public static final int OK = 100;
    public static final int ERR_MISSING = 200;
    public static final int ERR_MISMATCH = 201;
    public static final int ERR_INVALID = 202;

    // Items
    public static final int ITEM_SUNGLASSES = 1;
    public static final int ITEM_BELT = 2;
    public static final int ITEM_SCARF = 3;

    // Delimiter
    public static final String SEP = "\\|"; // for split regex
    public static final String SEP_RAW = "|"; // for building strings

    public static boolean isValidItem(int itemCode) {
	return itemCode == ITEM_SUNGLASSES || itemCode == ITEM_BELT || itemCode == ITEM_SCARF;
    }

    public static boolean isValidBusinessId(String id) {
	return id != null && id.matches("\\d{5}");
    }
}
