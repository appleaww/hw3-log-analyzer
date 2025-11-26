package academy.processor;

import java.io.Serializable;
import java.util.Comparator;
import java.util.Map;

public class ProtocolComparator implements Comparator<Map.Entry<String, Long>>, Serializable {
    private static final long serialVersionUID = 1L;

    private static final Map<String, Integer> PROTOCOL_ORDER = Map.of(
            "HTTP/1.1", 1,
            "HTTP/1.0", 2,
            "HTTP/2.1", 3,
            "grpc", 4);

    @Override
    public int compare(Map.Entry<String, Long> e1, Map.Entry<String, Long> e2) {
        Integer order1 = PROTOCOL_ORDER.get(e1.getKey());
        Integer order2 = PROTOCOL_ORDER.get(e2.getKey());

        if (order1 != null && order2 != null) {
            return order1.compareTo(order2);
        }
        if (order1 != null) return -1;
        if (order2 != null) return 1;

        int freqCompare = e2.getValue().compareTo(e1.getValue());
        if (freqCompare != 0) {
            return freqCompare;
        }
        return e1.getKey().compareTo(e2.getKey());
    }
}
