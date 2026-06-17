# KairoAuctions

KairoAuctions is a Paper auction house for survival and economy servers. It focuses on safe item storage, Vault-backed payments, SQLite/MySQL persistence, and plain inventory menus.

## Requirements

- Paper 1.21.8 or newer
- Java 21
- Vault with an economy plugin for buying, bidding, offers, and buy orders

## Features

- Fixed-price listings with optional partial stack purchases
- Timed bidding auctions with proxy bids
- Player offers stored in the database
- Buy orders with escrowed buyer funds
- Offline mailbox for items and money
- Configurable categories and GUI layouts
- SQLite by default, MySQL optionally
- Audit records for market actions
- Optional Redis update publishing

## Commands

Main aliases: `/auctionhouse`, `/auction`, `/ah`

- `/ah` or `/ah browse`
- `/ah sell <price> [amount]`
- `/ah auction <startingBid> [duration]`
- `/ah search <query>`
- `/ah buy <listingId> [amount]`
- `/ah bid <listingId> <amount>`
- `/ah maxbid <listingId> <amount>`
- `/ah offer <listingId> <amount>`
- `/ah cancel <listingId>`
- `/ah mailbox`
- `/ah claim`
- `/ah buyorder create <material> <quantity> <unitPrice>`
- `/ah watch <listingId>`
- `/ah stats`

Admin command:

- `/kairoauctions reload`
- `/kairoauctions debug`
- `/kairoauctions inspect <listingId>`
- `/kairoauctions migrate`
- `/kairoauctions stats`

## Permissions

- `kairoauctions.use`
- `kairoauctions.browse`
- `kairoauctions.sell`
- `kairoauctions.bid`
- `kairoauctions.offer`
- `kairoauctions.buyorder`
- `kairoauctions.mailbox`
- `kairoauctions.watchlist`
- `kairoauctions.admin`
- `kairoauctions.admin.reload`
- `kairoauctions.admin.inspect`
- `kairoauctions.admin.migrate`

## Configuration

- `config.yml` - market limits, durations, fees, tax, mailbox, performance
- `messages.yml` - player-facing text
- `guis.yml` - inventory menu layout
- `categories.yml` - category matching and icons
- `currencies.yml` - Vault currency display
- `rules.yml` - blocked items and transaction limits
- `database.yml` - SQLite, MySQL, pool, and Redis settings

SQLite works out of the box. Use MySQL when multiple servers share the same market. Redis is only for update messages; the database stays authoritative.

## Build

```bash
./gradlew clean test build
```

The jar is created at `build/libs/KairoAuctions-1.0.0.jar`.

## Notes

- The plugin keeps valuable offline deliveries in the mailbox.
- Missing Vault or an economy provider makes money actions fail cleanly.
- A real server test is still recommended before using the jar on a public server.

## License

MIT License. See `LICENSE`.
