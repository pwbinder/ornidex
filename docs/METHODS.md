# How Ornidex works out which birds are likely

Updated December 31, 2026

This is the source text for the explanation that visitors will see on the website. It covers the rules in [SPEC.md](SPEC.md) in plain language. Parts marked *(proposed)* are not final, so confirm them before publishing.

## Where the data comes from

Ornidex uses bird sightings that birders report to eBird, a project of the Cornell Lab of Ornithology. Birders record each outing as a checklist of the birds they found.

*The full eBird citation goes here.*

## What the percentage means

The percentage is the share of checklists that include a bird, for one county and one time of year. If 75 out of 100 checklists include a Northern Cardinal, it shows 75%.

It tells you how often birders report a bird. It does not tell you how many of that bird there are, or guarantee that you will see one.

Percentages are rounded to one decimal. Labels use the exact value, so a bird at 4.96% shows as 5.0% but is labeled Uncommon.

If a county has no checklists for that time of year, Ornidex says there is no data instead of showing 0%. If there are checklists but none include a bird, that bird is not listed.

## Which checklists count

- **The last 10 years are combined.** This gives quieter counties more data to work with.
- **Shared checklists count once.** When several birders share a checklist for the same outing, it counts as one, so group outings don't inflate the percentages.
- **Only complete checklists count** *(proposed)*. On these, birders say they reported every bird they could identify, so a missing bird means it was not reported.

## How birds are grouped

- **Subspecies count as their species.** For example, a sighting of a "Myrtle" Yellow-rumped Warbler counts as a Yellow-rumped Warbler.
- **Hybrids are left out.**
- **Sightings not identified to one species are left out,** such as "gull sp."

## How the year is divided

Each month has four "weeks", which makes 48 in a year:

| Week of the month | Days |
| --- | --- |
| First | 1–7 |
| Second | 8–14 |
| Third | 15–21 |
| Fourth | 22 to the end of the month |

The fourth is 7 to 10 days long, depending on the month. When you choose a date, you see results for the week it falls in.

## What the labels mean

| Label | Share of checklists |
| --- | --- |
| Abundant | 20% or more |
| Common | 5% to under 20% |
| Uncommon | 1% to under 5% |
| Rare | Under 1% |
