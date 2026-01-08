public class ClientRecord {
    private final String businessName;
    private final String businessId;

    private int sunglassesCount;
    private int beltCount;
    private int scarfCount;

    public ClientRecord(String businessName, String businessId) {
	this.businessName = businessName;
	this.businessId = businessId;
    }

    public String getBusinessName() {
	return businessName;
    }

    public String getBusinessId() {
	return businessId;
    }

    public void addOrder(int itemCode, int qty) {
	if (itemCode == Protocol.ITEM_SUNGLASSES)
	    sunglassesCount += qty;
	else if (itemCode == Protocol.ITEM_BELT)
	    beltCount += qty;
	else if (itemCode == Protocol.ITEM_SCARF)
	    scarfCount += qty;
    }

    @Override
    public String toString() {
	return businessName + " (" + businessId + ") => " + "Sunglasses=" + sunglassesCount + ", Belt=" + beltCount
		+ ", Scarf=" + scarfCount;
    }
}
