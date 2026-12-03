import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class text {
    public static void main(String[] args) {
        BitmapUserActiveSystem.UserMonthSignIn userSign = new BitmapUserActiveSystem.UserMonthSignIn(30);
        List<Integer> checkins= new ArrayList<>();
        System.out.println("请输入你几号打过卡（再次回车结束）");
        Scanner check= new Scanner(System.in);
        while (true){
            String line1 = check.nextLine().trim();
            if (line1.isEmpty()){
                break;
            }else {
                checkins.add(Integer.parseInt(line1));
            }
        }

        for (int d : checkins) {
            try {userSign.signIn(d);
            }catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        Scanner check1= new Scanner(System.in);
        while (true){
            System.out.println("你想查询本月哪一天是否打过卡(再次回车结束)");
            String line2 = check1.nextLine().trim();
            if (line2.isEmpty()){
                break;
            }else {
                System.out.println(line2+"号是否打卡: " + userSign.isSigned(Integer.parseInt(line2)));
            }
        }
        System.out.println("====== 月度打卡与连续签到统计 ======");
        System.out.println("本月累计打卡: " + userSign.getTotalSignedDays());
        System.out.println("本月最长连续签到天数: " + userSign.getMaxContinuousDays() + " 天");

        System.out.println("====== 平台日活 (DAU) 与跨日留存运算 ======");
        BitmapUserActiveSystem.PlatformActiveService service = new BitmapUserActiveSystem.PlatformActiveService();

        for (int id : Arrays.asList(101, 102, 103, 104, 105)) {
            service.recordActive("2026-06-01", id);
        }

        for (int id : Arrays.asList(103, 104, 105, 106, 107)) {
            service.recordActive("2026-06-02", id);
        }

        System.out.println("2026-06-01 DAU: " + service.getDau("2026-06-01"));
        System.out.println("2026-06-02 DAU: " + service.getDau("2026-06-02"));

        int retained = service.getBothDays("2026-06-01", "2026-06-02");
        System.out.println("两日连续活跃留存人数 (AND 交集): " + retained);

        int totalDistinct = service.getSingleDays("2026-06-01", "2026-06-02");
        System.out.println("两日累计去重活跃人数 (OR 并集): " + totalDistinct);
    }
}
