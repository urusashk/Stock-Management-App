package database.orderHistory;

import java.util.Objects;

public class OrderModel {
    private String stockName, orderType, orderMode, nfo, executedPrice, ltp, lotSize, orderStatus;

    public OrderModel(String stockName, String orderType, String orderMode, String nfo,
                      String executedPrice, String ltp, String lotSize, String orderStatus) {
        this.stockName = stockName;
        this.orderType = orderType;
        this.orderMode = orderMode;
        this.nfo = nfo;
        this.executedPrice = executedPrice;
        this.ltp = ltp;
        this.lotSize = lotSize;
        this.orderStatus = orderStatus;
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        OrderModel order = (OrderModel) obj;
        return stockName.equals(order.stockName) &&
                orderType.equals(order.orderType) &&
                orderMode.equals(order.orderMode) &&
                executedPrice.equals(order.executedPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stockName, orderType, orderMode, executedPrice);
    }

    public String getStockName() { return stockName; }
    public String getOrderType() { return orderType; }
    public String getOrderMode() { return orderMode; }
    public String getNfo() { return nfo; }
    public String getExecutedPrice() { return executedPrice; }
    public String getLtp() { return ltp; }
    public String getLotSize() { return lotSize; }
    public String getOrderStatus() { return orderStatus; }
}
