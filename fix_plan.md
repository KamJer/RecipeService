# Plan napraw - ShoppingListRecipesService

**Data utworzenia:** 2026-09-23
**Stack:** Spring Boot 3.5.4, Java 21, MariaDB, Spring Data JPA

---

## PRIORYTET 1: Bezpieczenstwo (KRYTYCZNE)

### 1.1. PUT/POST semantics odwrócone (MAJOR REST violation)

**Problem:** Endpoint `/recipes` obsluguje PUT jako **create** i POST jako **update** — odwrotnie niz REST convention.
**Lokalizacja:** `RecipeController.java:34,47`

```java
// Obecnie:
@PostMapping("/recipes")  // → tworzy nowy przepis (powinno byc PUT)
@PutMapping("/recipes")   // → aktualizuje istniejacy (powinno byc POST)
```

**Plan:**

Krok 1: Zmienic mappingi w RecipeController
- `@PutMapping("/recipes")` → create (create zasob)
- `@PostMapping("/recipes/{id}")` → update (aktualizacja konkretnego zasobu)

Krok 2: Upewnic sie ze frontend (ShoppingListWeb) wysyla poprawne metody HTTP
- `recipes.service.ts` — sprawdzic `saveRecipe()` — czy wysyla PUT czy POST
- Zmienic na zgodne z REST semantyka

Krok 3: Dodac backward compatibility (opcjonalnie)
- Jezeli frontend nie moze byc szybko zmieniony, dodac both methods z deprecation warning
- Log deprecated usage

**Testy:**
- `RecipeControllerTest.java` — PUT creates, POST updates
- Frontend: `recipes.service.spec.ts` — poprawne HTTP methods

---

## PRIORYTET 2: Jakosc kodu

### 2.1. `getRecipeById` null → NPE

**Problem:** `recipeRepository.findById(id).orElse(null)` — null zwracany zamiast exception, leads to NPE downstream.
**Lokalizacja:** `RecipeService.java:64`

**Plan:**

Krok 1: Zmienic na `orElseThrow(() -> new NoSuchElementException("Recipe not found: " + id))`

### 2.2. `IllegalAccessException` misuse

**Problem:** `IllegalAccessException` uzyty do kontrolowania flow biznesowego — powinen byc uzywany tylko reflection errors.
**Lokalizacja:** `RecipeService.java:108,114,131,138,158,164,170`

**Plan:**

Krok 1: Stworzyc custom exceptions:
- `RecipeAlreadyExistsException` — przy duplicate name
- `RecipeUpdateFailedException` — przy innych bledach update

Krok 2: Zmienic wszystkie `throw new IllegalAccessException(...)` na custom exceptions

### 2.3. Brak `@NoArgsConstructor` na RecipeDto

**Problem:** `RecipeRequestDto` bez `@NoArgsConstructor` — problem z JSON deserializacja.
**Lokalizacja:** `models/RecipeRequestDto.java`

**Plan:**

Krok 1: Dodac `@NoArgsConstructor` (z `@AllArgsConstructor` i `@Data`)

---

### 2.4. `@PreAuthorize` bez `@EnableMethodSecurity`

**Problem:** `@EnableMethodSecurity` declared ale `@PreAuthorize` nigdzie nie uzywany.
**Lokalizacja:** `ShoppingListRecipesServiceApplication.java`

**Plan:**

Krok 1: Dodac role-based access control
- `@PreAuthorize("hasRole('ADMIN')")` na admin endpoints
- `@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")` na write endpoints
- Public search endpoints bez auth

---

## PRIORYTET 3: Testy

### 3.1. Testy RecipeService

**Plan:**
- `RecipeServiceTest.java` — create, update, delete, search
- `RecipeServiceTest.java` — duplicate name handling, recipe not found

### 3.2. Testy RecipeController

**Plan:**
- `RecipeControllerTest.java` — wszystkie endpointy (public + protected)
- `RecipeControllerTest.java` — validation errors, 404, 409 conflict

### 3.3. Testy Integration

**Plan:**
- Full CRUD flow: create → read → update → delete
- Public search with filters (name, tags, products)

---

## PRIORYTET 4: Wydajnosc

### 4.1. Pagination na search endpoints

**Problem:** `searchByTags` i `searchByProducts` moglby zwrocic duzo results bez pagination.
**Lokalizacja:** `RecipeRepository.java`, `RecipeController.java`

**Plan:**

Krok 1: Dodac Pageable do search methods
- Zmienic zwracany typ na `Page<RecipeDto>`
- Dodac query params: `page`, `size`

---

## PRIORYTET 5: Cleanup

### 5.1. Usunac unnecessary dependencies

**Plan:**
- `pom.xml` — usunac explicit `hibernate-core` (Spring Boot manages)

### 5.2. Fix Flyway Maven plugin

**Plan:**
- Sprawdzic czy plugin config ma poprawna schema name
