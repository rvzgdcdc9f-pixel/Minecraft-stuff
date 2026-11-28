# BZ Flip Helper (Fabric, MC 26.1.2)

Info-only Bazaar flip assistant. Pulls the public endpoint
`https://api.hypixel.net/v2/skyblock/bazaar` (no API key needed) every 60s.

## Build
Requires JDK 25 and Gradle 9.4+.
    gradle wrapper      # once, if you don't have the wrapper
    ./gradlew build
Jar ends up in build/libs/. Drop it in your mods folder with Fabric API.

## Commands
/bzflip                  top 10 flips in chat
/bzflip refresh          force refresh
/bzflip hud              toggle HUD
/bzflip move             open HUD editor: drag to move, scroll to resize, R reset, Esc save
/bzflip set tax 1.125    your Bazaar tax % (upgrade-dependent)
/bzflip set minvolume N  min hourly volume (weekly/168)
/bzflip set budget N       coins per flip (default 1M)
/bzflip set maxsell N / maxbuy N   max minutes to fill sell/buy side (default 15)
/bzflip set fillshare 0.5  share of market flow you capture (lower = more conservative)
/bzflip set minprice N / maxprice N / minmargin N / maxmargin N / rows N

## How flips are calculated
buy order  = best buy order + 0.1
sell offer = best sell offer - 0.1
profit     = sell*(1 - tax) - buy
sell rate  = weekly instant-buys / 10080 per min * fillshare
buy rate   = weekly instant-sells / 10080 per min * fillshare
size       = min(budget/price, 71680, sell rate*15, buy rate*15)   -> fills in ~15 min
rank       = total profit / (buy ETA + sell ETA) in hours = coins/hour

## Easiest way to get the .jar (no setup)
1. Create a free GitHub repo and upload everything in this folder (keep the .github folder).
2. Open the repo's Actions tab, run "Build mod" (or it runs on upload).
3. Download the `bzflip-mod` artifact, unzip it, and use `bzflip-1.0.0.jar` (not the -sources one).
4. Put the jar plus Fabric API in your mods folder (Fabric Loader 0.18.4+, MC 26.1.x).
