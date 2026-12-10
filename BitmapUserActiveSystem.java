import java.util.*;

public class BitmapUserActiveSystem {

    public static class UserMonthSignIn {
        private final BitSet signBitmap = new BitSet(32);
        private final int daysInMonth;

        public UserMonthSignIn(int daysInMonth) {
            if (daysInMonth < 1 ||  31< daysInMonth) {
                throw new IllegalArgumentException("日期: " + daysInMonth + "不正常" );
            }
            this.daysInMonth = daysInMonth;
        }

        public void signIn(int dayOfMonth) {//签到
            if (dayOfMonth < 1 || dayOfMonth > daysInMonth) {
                throw new IllegalArgumentException("日期: " + dayOfMonth + "不正常" );
            }
            signBitmap.set(dayOfMonth - 1);//把那个索引的东西设置为1（True）
        }

        public boolean isSigned(int dayOfMonth) {//判断是否签到
            if (dayOfMonth < 1 || dayOfMonth > daysInMonth) {
                throw new IllegalArgumentException("日期: " + dayOfMonth + "不正常");
            }
            return signBitmap.get(dayOfMonth - 1);//如果是1就返回True
        }

        public int getTotalSignedDays() {
            return signBitmap.cardinality();//统计数位图里1的个数
        }

        public int getMaxContinuousDays() {//找最大连续签到
            int maxSign = 0;
            int currentSign = 0;
            for (int day = 0; day < daysInMonth; day++) {
                if (signBitmap.get(day)) {
                    currentSign++;
                    maxSign = Math.max(maxSign, currentSign);
                } else {
                    currentSign = 0;
                }
            }
            return maxSign;
        }
    }

    public static class PlatformActiveService {
        private static final int MAX_USER_ID = 100_000_000;
        // 最大保留天数，防止内存无限增长
        private static final int MAX_CACHE_DAYS = 30;
        private final Map<String, BitSet> activemaps = new HashMap<>();

        public synchronized void recordActive(String date, int userId) {
            if (!activemaps.containsKey(date) && activemaps.size() >= MAX_CACHE_DAYS) {
                String oldestDate = Collections.min(activemaps.keySet());
                activemaps.remove(oldestDate);
            }
            BitSet bitSet = activemaps.get(date);
            if (bitSet == null) {
                bitSet = new BitSet(MAX_USER_ID);
                activemaps.put(date, bitSet);
            }
            bitSet.set(userId);
        }

        public synchronized int getDau(String date) {//这天活跃的人数
            BitSet bs = activemaps.get(date);
            if (bs != null) {
                return bs.cardinality();
            }
            else{
                return 0;
            }
        }

        public synchronized int getBothDays(String date1, String date2) {//共同活跃数
            BitSet bs1 = activemaps.get(date1);
            BitSet bs2 = activemaps.get(date2);
            if (bs1 == null || bs2 == null) {
                return 0;
            }
            BitSet intersection = (BitSet) bs1.clone();//克隆出来的类型是object
            intersection.and(bs2);
            return intersection.cardinality();
        }

        public synchronized int getSingleDays(String date1, String date2) {//至少一次
            BitSet bs1 = activemaps.get(date1);
            BitSet bs2 = activemaps.get(date2);
            if (bs1 == null && bs2 == null) {
                return 0;
            }
            if (bs1 == null) {
                return bs2.cardinality();
            }
            if (bs2 == null) {
                return bs1.cardinality();
            }

            BitSet union = (BitSet) bs1.clone();
            union.or(bs2);
            return union.cardinality();
        }
    }


}

