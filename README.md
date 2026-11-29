# Order Processing Pipeline

A Core Java mini-project demonstrating functional composition, Stream API validation and aggregation pipelines, priority-based discount resolution, and asynchronous task execution with `CompletableFuture`.

## Overview

`Main.java` models a sample order batch (`Order` and `Result` records) and runs four stages:

- **Validation & Discount Pipeline:** Validates orders (`items`, `total`, and `customer`) using an `OrderValidator` functional interface, applies the first matching `DiscountRule` (`10%` at `>= 50,000`, `5%` at `>= 10,000`, `2%` at `>= 5,000` with `findFirst()`), and produces a `Result` with `finalPrice` or validation errors.
- **Formatted Reporting:** Prints per-order pricing breakdowns (`original -> final` and `discount`) for valid orders or failure reasons for invalid orders.
- **Asynchronous Processing:** Dispatches concurrent tasks per order using `CompletableFuture.supplyAsync(...)` and coordinates completion with `CompletableFuture.allOf(...).join()`.
- **Revenue & Status Aggregations:** Computes total revenue across valid orders and partitions order counts into `"valid"` and `"invalid"` buckets via `Collectors.partitioningBy` and `Collectors.toMap`.

## Project Structure

```text
.
├── Main.java    # Functional interfaces, records, stream pipelines, and async runner
└── README.md