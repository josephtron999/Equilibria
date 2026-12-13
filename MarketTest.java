import java.util.*;
public class MarketTest {
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    public static void main(String[] args) {
        check(Equilibria.gini(new int[]{0,10})==5000);
        check(Equilibria.gini(new int[]{10,10})==0);
        for(int seed=0;seed<20;seed++) {
            var root=new Equilibria.Market(200,seed);
            long total=Arrays.stream(root.cash).asLongStream().sum();
            Equilibria.run(root,30,0,0);
            int[] before=root.cash.clone();
            for(int tax:new int[]{0,10,20}) for(int cut:new int[]{0,50}) {
                var a=root.fork();
                var b=root.fork();
                for(int day=0;day<90;day++) {
                    var p=a.step(tax,cut);
                    check(p.equals(b.step(tax,cut)));
                    check(Arrays.stream(a.cash).asLongStream().sum()==total);
                    check(Arrays.stream(a.cash).min().getAsInt()>=0);
                    check(Arrays.stream(a.goods).min().getAsInt()>=0);
                    check(p.trades()<=100 && p.trades()>=0);
                }
                check(Arrays.equals(root.cash,before) && root.day==30);
            }
        }
        System.out.println("Passed 120 branch replays and accounting checks");
    }
}
