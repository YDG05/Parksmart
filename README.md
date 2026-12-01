# ParkSmart: Smart Parking Lot Management & Space Allocation System

## Overview

ParkSmart manages a 50-space parking lot arranged as a 5 x 10 grid. It assigns
spaces automatically, tracks parked vehicles, holds overflow vehicles in a
waiting queue, finds vehicles by license plate, and calculates parking fees.

All core data structures are implemented from scratch in Java. Java's
`HashMap`, `PriorityQueue`, `ArrayDeque`, and `LinkedList` are not used for them.

This phase covers the in-memory core only. There is no UI, REST API, or
database yet.

## Implemented Data Structures

| Structure | Class | Used for | Key operations |
|---|---|---|---|
| 2D array | `ParkingGrid`, `ParkingSpace` | Physical 5 x 10 layout | O(1) access, assign, release; O(1) occupancy counter |
| Circular-array queue | `VehicleQueue` | Waiting vehicles (FIFO) | O(1) enqueue, dequeue, peek; O(Q) fair skipping |
| Hash table (separate chaining) | `VehicleHashTable` | Plate to active vehicle lookup | Average O(1) put, get, remove; worst case O(N) |
| Linear search | `VehicleHashTable.linearSearch` | Baseline and verification | O(N), reports records inspected |
| Array-based min-heap | `ParkingMinHeap` | Picking the best available space | O(log N) insert and extractMin; O(1) peekMin |

## Other Components

- `SpaceAllocator`: builds a heap of free, compatible spaces and extracts the best one.
- `FeeCalculator`: 100 units per started hour, minimum one hour, waiting time excluded.
- `ParkingLot`: connects the grid, queue, hash table, and allocator for entry and checkout.
- `Eligibility`, `PlateUtil`, `ActiveVehicle`, `WaitingVehicle`, `Receipt`: supporting classes.
- `Demo`: console demonstration of all structures.

## Design Decisions

- **Layout:** the entrance is at (0,0) and distance is `row + col`.
  - Accessible: (0,0), (0,1), (1,0)
  - VIP: (0,2), (1,1), (2,0)
  - EV: row 4, columns 0 to 3
  - All other spaces (40) are standard.
- **Heap score:** `row + col`. Ties are broken by lower row, then lower column.
- **Allocation policy:** a vehicle gets the closest free space of its own category. Special vehicles (accessible, EV, VIP) fall back to a standard space if none of their own type is free. Standard vehicles never use designated spaces.
- **Waiting queue:** FIFO with eligibility. When a space is released, the first eligible waiting vehicle is admitted. Skipped vehicles keep their relative order. The queue has a fixed capacity and rejects new vehicles when full without overwriting anyone.
- **Plates:** trimmed and converted to uppercase. Duplicate active plates (parked or waiting) are rejected.
- **Billing:** `ceil(elapsed seconds / 3600) x hourly rate`. Billing starts when the vehicle is parked, not when it joins the queue.

## Project Structure

```
src/main/java/parksmart/   core classes and Demo
src/test/java/parksmart/   JUnit 5 tests
pom.xml                    Maven build (Java 17, JUnit 5)
```

## How to Run

Requirements: Java 17 or newer, Maven.

Run all tests:

```
mvn test
```

Run the demo: run `parksmart.Demo` from the IDE (or from the command line after `mvn compile`).

## Test Results

| Test class | Tests | Covers |
|---|---|---|
| `ParkingGridTest` | 8 | Empty grid, assign and release, occupied and empty errors, out-of-bounds, counter vs full scan, layout counts |
| `VehicleQueueTest` | 12 | Empty queue, FIFO order, full queue, wrap-around, null input, fair skipping, no eligible vehicle, position lookup, invalid capacity |
| `VehicleHashTableTest` | 10 | Empty table, put and get, normalization, duplicate keys, remove, collisions (single bucket), linear search count, hash vs linear agreement, invalid input |
| `ParkingMinHeapTest` | 7 | Empty heap, sorted extraction, tie-break rule, peek, full heap, single element, 50 reverse inserts |
| `SpaceAllocatorTest` | 5 | Closest-space choice, accessible order, EV space, fallback to standard, standard never uses designated spaces |
| `FeeCalculatorTest` | 6 | 125 minutes = 300 units, exact hour, one second over, zero duration, exit before entry, negative rate |
| `ParkingLotTest` | 6 | Entry updates all structures, duplicate plates, queue and admission on checkout, receipt, unknown vehicle, full queue |
| **Total** | **54** | **0 failures** |

## Progress Review

**Completed:** grid, circular queue with fair skipping, hash table with chaining, linear search with inspected-record counter, min-heap, space allocator, fee calculator, parking lot logic, console demo, and unit tests for edge cases.

**Current challenges:**
- Defining the heap tie-break rule.
- Keeping the grid, hash table, and queue consistent after checkout.

**Remaining work:**
- Spring Boot REST API
- SQL Server persistence and recovery on restart
- React user interface
- Performance evaluation 
