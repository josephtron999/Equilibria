import java.util.*;
import java.nio.file.*;
import java.util.stream.*;

public class Equilibria {
    record Order(int id, int price) {}
    record Point(int day, int price, int trades, int gini, long fees) {}
    static class Market {
        int[] cash, goods;
        int day, price = 100;
        long seed;
        Market(int n, long seed) {
            this.seed = seed;
            cash = new int[n];
            goods = new int[n];
            var rng = new SplittableRandom(seed);
            for (int i=0; i<n; i++) cash[i] = rng.nextInt(100, 10001);
        }
        Market fork() {
            Market copy = new Market(0, seed);
            copy.day = day;
            copy.price = price;
            copy.cash = cash.clone();
            copy.goods = goods.clone();
            return copy;
        }
        Point step(int tax, int shock) {
            // Same draws across branches, including when an order is skipped.
            var rng = new SplittableRandom(seed + ++day);
            int n = cash.length;
            var bids = new ArrayList<Order>();
            var asks = new ArrayList<Order>();
            for (int i=0; i<n; i++) {
                int roll = rng.nextInt(100), noise = rng.nextInt(-25,26);
                if (i%2 == 0) {
                    if (roll >= shock) goods[i]++;
                    if (goods[i]>0) asks.add(new Order(i, Math.max(1,price + noise - Math.min(20,goods[i]))));
                } else {
                    int bid = Math.min(cash[i], price + noise + Math.min(15,cash[i]/500));
                    if (bid>0) bids.add(new Order(i,bid));
                }
            }
            bids.sort(Comparator.comparingInt(Order::price).reversed());
            asks.sort(Comparator.comparingInt(Order::price));
            int k=0;
            long revenue=0, volume=0;
            while (k < Math.min(bids.size(),asks.size())) {
                Order b=bids.get(k), a=asks.get(k);
                if (b.price < a.price) break;
                int paid=(b.price+a.price)/2, fee=paid*tax/100;
                cash[b.id]-=paid;
                cash[a.id]+=paid-fee;
                goods[a.id]--; // Buyer consumes immediately.
                revenue+=fee;
                volume+=paid;
                k++;
            }
            for (int i=0; i<n; i++)
                cash[(i+day)%n]+=(int)(revenue/n)+(i<revenue%n?1:0);
            if (k>0) price=(int)(volume/k);
            return new Point(day,price,k,gini(cash),revenue);
        }
    }
    static int gini(int[] cash) {
        int[] sorted = cash.clone();
        Arrays.sort(sorted);
        long diff=0,total=0;
        for(int i=0;i<sorted.length;i++) {
            diff+=(2L*i+1-sorted.length)*sorted[i];
            total+=sorted[i];
        }
        return total==0?0:(int)Math.round(10000.0*diff/total/sorted.length);
    }
    static List<Point> run(Market m,int days,int tax,int shock) {
        var points=new ArrayList<Point>();
        for(int i=0;i<days;i++) points.add(m.step(tax,shock));
        return points;
    }
    public static void main(String[] args) throws Exception {
        int n=args.length>0?Integer.parseInt(args[0]):2000;
        long seed=args.length>1?Long.parseLong(args[1]):42;
        if(n<2 || n>100000 || n%2!=0) throw new IllegalArgumentException("Use an even population from 2 to 100000");
        Market root=new Market(n,seed);
        var shared=run(root,30,0,0);
        var scenarios=IntStream.range(0,6).parallel().mapToObj(i->{
            var series=new ArrayList<>(shared);
            series.addAll(run(root.fork(),90,i%3*10,i/3*50));
            return series;
        }).toList();
        String data=scenarios.stream().map(s->s.stream().map(p->
            "["+p.day+","+p.price+","+p.trades+","+p.gini+","+p.fees+"]")
            .collect(Collectors.joining(",","[","]"))).collect(Collectors.joining(",","[","]"));
        Files.writeString(Path.of("index.html"),Files.readString(Path.of("dashboard.html"))
            .replace("/*DATA*/",data).replace("@N@",""+n).replace("@SEED@",""+seed));
        System.out.println("Trades across six paths (shared days counted once): "+
            (shared.stream().mapToLong(Point::trades).sum()+scenarios.stream()
            .flatMap(s->s.stream().skip(30)).mapToLong(Point::trades).sum()));
    }
}
