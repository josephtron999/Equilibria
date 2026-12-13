# Equilibria

What happens to trade when a market taxes sales and distributes the proceeds equally? Open **index.html** after downloading the repository. Change the tax, cut production, scrub through time or replay the experiment. The dashboard runs offline and reads six precomputed paths.

## Reproduce the experiment

Use JDK 17 or later in the repository directory. No external dependencies.

```sh
javac Equilibria.java MarketTest.java
java MarketTest
java Equilibria 100000 42
```

Arguments are even population (2–100000) and seed. Defaults are 2000 and 42. The last command regenerates index.html from dashboard.html. For the included run, 17,149,221 trades cleared counting the first 30 days once.

## Model

- Half the population produces a single good. The other half buys it for immediate consumption. Agents begin with 100–10000 credits. Producers accumulate unsold inventory.
- Each day each producer makes one unit with probability 1 or 0.5. A cut changes this probability, not existing stock. Each stocked seller asks the prior mean price plus uniform integer noise from −25 to 25 minus up to 20 credits for inventory. Buyers add the same range of independent noise and a cash premium capped at 15. Bids cannot exceed cash.
- Sort bids high to low and asks low to high, preserving agent order for ties. Match crossing pairs once each at the rounded-down midpoint. Daily sorting costs O(n log n) time and O(n) space per branch.
- Deduct 0%, 10% or 20% from each sale, rounding tax down. Redistribute all receipts equally with leftover credits assigned in rotating order. Cash Gini excludes inventory.
- After day 30, copy balances, stock, price, day and seed into six parallel branches. Random draws depend on day and seed with fixed draws per agent. All branches experience the same underlying shocks. Tests compare daily replay metrics, check isolation and verify accounting over 20 seeds.

## Reading the results

On day 120 with seed 42 and 100,000 agents, the unchanged market cleared 28,895 trades. A 20% tax with rebates and normal production cleared 32,759. The rebate replenishes buyer cash as sellers accumulate proceeds. This is a single simulated comparison. Fixed roles, no wages, no strategic responses to tax and integer rounding strongly constrain interpretation. Higher trade counts alone do not establish higher welfare.
