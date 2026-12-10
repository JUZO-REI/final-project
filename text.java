import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class text {
    public static void main(String[] args) {
        System.out.println("请输入这个月的总天数");
        Scanner month =new Scanner(System.in);
        int m=0;
        while (true){
            int ms = month.nextInt();
            if (ms<1 || ms>31){
                System.out.println("数据不符合常理,请重新输入");
            }else {
                m=ms;
                break;
            }
        }
        BitmapUserActiveSystem.UserMonthSignIn userSign = new BitmapUserActiveSystem.UserMonthSignIn(m);
        List<Integer> checkins= new ArrayList<>();
        System.out.println("请输入打卡日期（1~30，回车空行结束录入）");
        Scanner check= new Scanner(System.in);
        while (true){
            String line1 = check.nextLine().trim();
            if (line1.isEmpty()){
                break;
            }else {
                try{
                checkins.add(Integer.parseInt(line1));
                } catch (NumberFormatException e) {
                    System.out.println("数字类型错误！！");
                }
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
                try{
                    System.out.println(line2+"号是否打卡: " + userSign.isSigned(Integer.parseInt(line2)));
                } catch (NumberFormatException e) {
                    System.out.println("数字类型错误！！");
                }

            }
        }
        System.out.println("====== 月度打卡与连续签到统计 ======");
        System.out.println("本月累计打卡: " + userSign.getTotalSignedDays());
        System.out.println("本月最长连续签到天数: " + userSign.getMaxContinuousDays() + " 天");

        System.out.println("===== 平台日活（DAU）与跨日留存运算 =====");
        BitmapUserActiveSystem.PlatformActiveService service = new BitmapUserActiveSystem.PlatformActiveService();

// 预置
        for (int id : Arrays.asList(101, 102, 103, 104, 105)) {
            service.recordActive("2026-06-01", id);
        }
        for (int id : Arrays.asList(103, 104, 105, 106, 107)) {
            service.recordActive("2026-06-02", id);
        }

        Scanner sc = new Scanner(System.in);
        String date1 = null, date2 = null;

// 输入第一个日期
        while (true) {
            System.out.print("请输入第一个日期（yyyy-MM-dd）：");
            String d = sc.nextLine().trim();
            try {
                LocalDate.parse(d);
                date1 = d;
                break;
            } catch (DateTimeParseException e) {
                System.out.println("日期格式错误，请按 yyyy-MM-dd 重新输入！");
            }
        }
// 输入第二个日期
        while (true) {
            System.out.print("请输入第二个日期（yyyy-MM-dd）：");
            String d = sc.nextLine().trim();
            try {
                LocalDate.parse(d);
                date2 = d;
                break;
            } catch (DateTimeParseException e) {
                System.out.println("日期格式错误，请按 yyyy-MM-dd 重新输入！");
            }
        }

        System.out.println(date1 + " DAU：" + service.getDau(date1));
        System.out.println(date2 + " DAU：" + service.getDau(date2));

        int retained = service.getBothDays(date1, date2);
        System.out.println("两日连续活跃留存人数（AND 交集）：" + retained);

        int totalDistinct = service.getSingleDays(date1, date2);
        System.out.println("两日累计去重活跃人数（OR 并集）：" + totalDistinct);

        sc.close();
    }
}
