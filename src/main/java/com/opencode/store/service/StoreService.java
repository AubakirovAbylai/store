package com.opencode.store.service;

import com.opencode.store.entity.AppUser;
import com.opencode.store.entity.Category;
import com.opencode.store.entity.Item;
import com.opencode.store.entity.Receipt;
import com.opencode.store.entity.Sale;
import com.opencode.store.entity.SaleItem;
import com.opencode.store.entity.StoreSubscription;
import com.opencode.store.entity.UserRole;
import com.opencode.store.entity.WriteOff;
import com.opencode.store.repository.AppUserRepository;
import com.opencode.store.repository.CategoryRepository;
import com.opencode.store.repository.ItemRepository;
import com.opencode.store.repository.ReceiptRepository;
import com.opencode.store.repository.SaleItemRepository;
import com.opencode.store.repository.SaleRepository;
import com.opencode.store.repository.StoreSubscriptionRepository;
import com.opencode.store.repository.WriteOffRepository;
import com.opencode.store.web.AdminUserForm;
import com.opencode.store.web.CategoryForm;
import com.opencode.store.web.DashboardStats;
import com.opencode.store.web.ItemForm;
import com.opencode.store.web.ProductStockView;
import com.opencode.store.web.ReceiptForm;
import com.opencode.store.web.ReceiptItemForm;
import com.opencode.store.web.SaleForm;
import com.opencode.store.web.SaleDaySummary;
import com.opencode.store.web.SaleItemForm;
import com.opencode.store.web.SimpleReceiptForm;
import com.opencode.store.web.SubscriptionForm;
import com.opencode.store.web.WriteOffForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Collator;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StoreService {

    private static final Logger logger = LoggerFactory.getLogger(StoreService.class);
    private static final Collator RU_TEXT_COLLATOR = buildRuTextCollator();
    private static final List<String> DEFAULT_SUPPLIERS = List.of(
            "Food Trade",
            "RG Brands Kazakhstan",
            "Coca-Cola Kazakhstan",
            "Eurasian Foods",
            "Danone",
            "Адал",
            "Маслодел",
            "Рубиком",
            "ДЕП",
            "Common Market Corporation",
            "ФудМастер",
            "Efes Kazakhstan"
    );

    private final ItemRepository itemRepository;
    private final ReceiptRepository receiptRepository;
    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final CategoryRepository categoryRepository;
    private final WriteOffRepository writeOffRepository;
    private final AppUserRepository appUserRepository;
    private final StoreSubscriptionRepository storeSubscriptionRepository;
    private final PasswordEncoder passwordEncoder;

    public StoreService(ItemRepository itemRepository,
                        ReceiptRepository receiptRepository,
                        SaleRepository saleRepository,
                        SaleItemRepository saleItemRepository,
                        CategoryRepository categoryRepository,
                        WriteOffRepository writeOffRepository,
                        AppUserRepository appUserRepository,
                        StoreSubscriptionRepository storeSubscriptionRepository,
                        PasswordEncoder passwordEncoder) {
        this.itemRepository = itemRepository;
        this.receiptRepository = receiptRepository;
        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.categoryRepository = categoryRepository;
        this.writeOffRepository = writeOffRepository;
        this.appUserRepository = appUserRepository;
        this.storeSubscriptionRepository = storeSubscriptionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Item> getAllItems() {
        return itemRepository.findAll().stream()
                .sorted(Comparator.comparing(Item::getName, RU_TEXT_COLLATOR))
                .toList();
    }

    public List<ProductStockView> getAllItemViews() {
        return getAllItems().stream()
                .map(this::buildProductStockView)
                .toList();
    }

    public List<ProductStockView> getTopStockItems(int limit) {
        return getAllItems().stream()
                .map(this::buildProductStockView)
                .sorted(Comparator.comparingInt(ProductStockView::stockValue).reversed()
                        .thenComparing(view -> view.item().getName(), String.CASE_INSENSITIVE_ORDER))
                .limit(limit)
                .toList();
    }

    public Item getItem(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден"));
    }

    @Transactional
    public void createItem(ItemForm form) {
        Item item = new Item();
        applyItemForm(item, form, null);
        itemRepository.save(item);
    }

    @Transactional
    public void updateItem(Long itemId, ItemForm form) {
        Item item = getItem(itemId);
        applyItemForm(item, form, itemId);
        itemRepository.save(item);
    }

    @Transactional
    public void deleteItem(Long itemId) {
        if (receiptRepository.existsByItemId(itemId)
                || saleItemRepository.existsByItemId(itemId)
                || writeOffRepository.existsByItemId(itemId)) {
            throw new IllegalStateException("Нельзя удалить товар, по которому уже есть приход, продажа или списание");
        }
        itemRepository.deleteById(itemId);
    }

    public ItemForm buildItemForm() {
        return new ItemForm();
    }

    public ItemForm getItemForm(Long itemId) {
        Item item = getItem(itemId);
        ItemForm form = new ItemForm();
        form.setName(item.getName());
        form.setBarcode(item.getBarcode());
        if (item.getCategory() != null) {
            form.setCategoryId(item.getCategory().getId());
        }
        form.setSupplier(item.getSupplier());
        form.setUnit(item.getUnit());
        form.setNotes(item.getNotes());
        return form;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll().stream()
                .sorted(Comparator.comparing(Category::getName, RU_TEXT_COLLATOR))
                .toList();
    }

    public Map<Long, Long> getCategoryItemCounts() {
        Map<Long, Long> counts = new LinkedHashMap<>();
        for (Category category : getAllCategories()) {
            counts.put(category.getId(), itemRepository.countByCategoryId(category.getId()));
        }
        return counts;
    }

    public Category getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));
    }

    @Transactional
    public void createCategory(CategoryForm form) {
        String categoryName = normalizeRequired(form.getName());
        if (categoryRepository.existsByName(categoryName)) {
            throw new IllegalArgumentException("Категория с таким названием уже существует");
        }

        Category category = new Category();
        category.setName(categoryName);
        category.setDescription(normalizeOptional(form.getDescription()));
        categoryRepository.save(category);
    }

    @Transactional
    public void updateCategory(Long categoryId, CategoryForm form) {
        Category category = getCategory(categoryId);
        String categoryName = normalizeRequired(form.getName());
        if (!category.getName().equals(categoryName) && categoryRepository.existsByName(categoryName)) {
            throw new IllegalArgumentException("Категория с таким названием уже существует");
        }

        category.setName(categoryName);
        category.setDescription(normalizeOptional(form.getDescription()));
        categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        Category category = getCategory(categoryId);
        if (!category.getItems().isEmpty()) {
            throw new IllegalStateException("Нельзя удалить категорию, в которой есть товары");
        }
        categoryRepository.delete(category);
    }

    public CategoryForm buildCategoryForm() {
        return new CategoryForm();
    }

    public CategoryForm getCategoryForm(Long categoryId) {
        Category category = getCategory(categoryId);
        CategoryForm form = new CategoryForm();
        form.setName(category.getName());
        form.setDescription(category.getDescription());
        return form;
    }

    public List<String> getSupplierOptions() {
        LinkedHashSet<String> options = new LinkedHashSet<>(DEFAULT_SUPPLIERS);
        options.addAll(itemRepository.findDistinctSuppliers());
        return options.stream()
                .sorted(RU_TEXT_COLLATOR)
                .toList();
    }

    @Transactional
    public void registerReceipt(ReceiptForm form) {
        List<ReceiptItemForm> items = form.getItems() == null ? List.of() : form.getItems();
        boolean hasAnyItem = false;

        for (ReceiptItemForm item : items) {
            if (item.getItemId() == null || item.getQuantity() == null || item.getPurchasePrice() == null) {
                continue;
            }

            hasAnyItem = true;
            Receipt receipt = new Receipt();
            Item itemEntity = getItem(item.getItemId());
            int purchasePrice = normalizeMoney(item.getPurchasePrice());
            int quantity = normalizeCount(item.getQuantity());
            int markup = normalizePercent(item.getMarkupPercentage());

            receipt.setReceiptType(form.getReceiptType());
            receipt.setItem(itemEntity);
            receipt.setQuantity(quantity);
            receipt.setPurchasePrice(purchasePrice);
            receipt.setTotalCost(quantity * purchasePrice);
            receipt.setReceivedOn(form.getReceivedOn());
            receipt.setComment(normalizeOptional(form.getComment()));
            receipt.setSupplierName(itemEntity.getSupplier());
            receipt.setMarkupPercentage(markup);
            receipt.setSalePrice(calculateSalePrice(purchasePrice, markup));
            receiptRepository.save(receipt);
        }

        if (!hasAnyItem) {
            throw new IllegalArgumentException("Добавь хотя бы одну позицию в приход");
        }
    }

    @Transactional
    public void registerSimpleReceipt(SimpleReceiptForm form) {
        Item item = getItem(form.getItemId());
        int quantity = normalizeCount(form.getQuantity());
        int purchasePrice = normalizeMoney(form.getPurchasePrice());
        int markup = normalizePercent(form.getMarkupPercentage());

        Receipt receipt = new Receipt();
        receipt.setReceiptType("simple");
        receipt.setItem(item);
        receipt.setQuantity(quantity);
        receipt.setPurchasePrice(purchasePrice);
        receipt.setTotalCost(quantity * purchasePrice);
        receipt.setReceivedOn(form.getReceivedOn());
        receipt.setMarkupPercentage(markup);
        receipt.setSalePrice(calculateSalePrice(purchasePrice, markup));
        receipt.setSupplierName(item.getSupplier());
        receipt.setComment(normalizeOptional(form.getComment()));
        receiptRepository.save(receipt);
    }

    public List<Receipt> getAllReceipts() {
        return receiptRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Receipt> getRecentReceipts() {
        return receiptRepository.findTop10ByOrderByCreatedAtDesc();
    }

    @Transactional
    public void registerWriteOff(WriteOffForm form) {
        Item item = getItem(form.getItemId());
        int quantity = normalizeCount(form.getQuantity());
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество списания должно быть не менее 1");
        }

        int stock = calculateCurrentStock(form.getItemId());
        if (quantity > stock) {
            throw new IllegalStateException("Нельзя списать больше, чем есть в остатке");
        }

        WriteOff writeOff = new WriteOff();
        writeOff.setItem(item);
        writeOff.setQuantity(quantity);
        writeOff.setReason(normalizeRequired(form.getReason()));
        writeOff.setWrittenOffOn(form.getWrittenOffOn());
        writeOff.setComment(normalizeOptional(form.getComment()));
        writeOffRepository.save(writeOff);
    }

    public WriteOffForm buildWriteOffForm() {
        WriteOffForm form = new WriteOffForm();
        form.setWrittenOffOn(LocalDate.now());
        form.setReason("Порча");
        return form;
    }

    public List<WriteOff> getAllWriteOffs() {
        return writeOffRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<String> getWriteOffReasons() {
        return List.of("Порча", "Бой", "Срок годности", "Потеря", "Внутреннее использование", "Инвентаризация");
    }

    public ReceiptForm buildReceiptForm() {
        ReceiptForm form = new ReceiptForm();
        form.setReceivedOn(LocalDate.now());
        form.setItems(List.of(new ReceiptItemForm()));
        return form;
    }

    public SimpleReceiptForm buildSimpleReceiptForm() {
        SimpleReceiptForm form = new SimpleReceiptForm();
        form.setReceivedOn(LocalDate.now());
        form.setMarkupPercentage(0);
        return form;
    }

    @Transactional
    public void registerSale(SaleForm form) {
        List<SaleItemForm> saleLines = form.getItems() == null ? List.of() : form.getItems().stream()
                .filter(line -> line.getItemId() != null)
                .toList();

        if (saleLines.isEmpty()) {
            throw new IllegalArgumentException("Добавь хотя бы одну позицию в продажу");
        }

        Map<Long, Integer> requestedQuantities = new LinkedHashMap<>();
        for (SaleItemForm line : saleLines) {
            int quantity = normalizeCount(line.getQuantity());
            Integer currentSalePrice = getCurrentSalePrice(line.getItemId());
            int unitPrice = normalizeMoney(currentSalePrice);
            if (quantity <= 0) {
                throw new IllegalArgumentException("Количество в продаже должно быть не менее 1");
            }
            if (unitPrice <= 0) {
                throw new IllegalArgumentException("У товара нет цены продажи. Сначала оформи приход с наценкой");
            }
            requestedQuantities.merge(line.getItemId(), quantity, Integer::sum);
        }

        for (Map.Entry<Long, Integer> entry : requestedQuantities.entrySet()) {
            int stock = calculateCurrentStock(entry.getKey());
            if (entry.getValue() > stock) {
                Item item = getItem(entry.getKey());
                throw new IllegalStateException("Недостаточно остатка для товара: " + item.getName());
            }
        }

        Sale sale = new Sale();
        sale.setSoldOn(form.getSoldOn());
        sale.setComment(normalizeOptional(form.getComment()));

        int totalAmount = 0;
        List<SaleItem> saleItems = new ArrayList<>();
        for (SaleItemForm line : saleLines) {
            Item item = getItem(line.getItemId());
            int quantity = normalizeCount(line.getQuantity());
            int unitPrice = normalizeMoney(getCurrentSalePrice(line.getItemId()));
            int lineTotal = quantity * unitPrice;

            SaleItem saleItem = new SaleItem();
            saleItem.setSale(sale);
            saleItem.setItem(item);
            saleItem.setQuantity(quantity);
            saleItem.setUnitPrice(unitPrice);
            saleItem.setLineTotal(lineTotal);
            saleItems.add(saleItem);
            totalAmount += lineTotal;
        }

        sale.setItems(saleItems);
        sale.setTotalAmount(totalAmount);
        saleRepository.save(sale);
    }

    public List<Sale> getAllSales() {
        return saleRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Sale> getRecentSales() {
        return saleRepository.findTop10ByOrderByCreatedAtDesc();
    }

    public List<SaleDaySummary> getSaleDaySummaries() {
        return saleRepository.findAll().stream()
                .sorted(Comparator.comparing(Sale::getSoldOn).reversed())
                .collect(Collectors.groupingBy(Sale::getSoldOn, LinkedHashMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> new SaleDaySummary(
                        entry.getKey(),
                        entry.getValue().size(),
                        entry.getValue().stream().map(Sale::getTotalAmount).reduce(0, Integer::sum)
                ))
                .toList();
    }

    public SaleForm buildSaleForm() {
        SaleForm form = new SaleForm();
        form.setSoldOn(LocalDate.now());
        form.setItems(List.of(new SaleItemForm()));
        return form;
    }

    public DashboardStats getDashboardStats() {
        List<Item> items = itemRepository.findAll();
        List<Sale> sales = saleRepository.findAll();

        int inventoryValue = items.stream()
                .map(Item::getId)
                .map(this::calculateStockValue)
                .reduce(0, Integer::sum);

        int salesRevenue = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(0, Integer::sum);

        LocalDate weekStart = LocalDate.now().minusDays(6);
        int weeklyPurchaseTotal = normalizeMoney(receiptRepository.sumTotalCostFromDate(weekStart));

        YearMonth previousMonth = YearMonth.now().minusMonths(1);
        int previousMonthPurchaseTotal = normalizeMoney(
                receiptRepository.sumTotalCostBetweenDates(previousMonth.atDay(1), previousMonth.atEndOfMonth())
        );

        long lowStockCount = items.stream()
                .filter(item -> calculateCurrentStock(item.getId()) <= 0)
                .count();

        return new DashboardStats(
                items.size(),
                (int) lowStockCount,
                inventoryValue,
                salesRevenue,
                weeklyPurchaseTotal,
                previousMonthPurchaseTotal
        );
    }

    public int calculateCurrentStock(Long itemId) {
        int totalReceipts = normalizeCount(receiptRepository.sumQuantityByItemId(itemId));
        int totalSales = normalizeCount(saleItemRepository.sumQuantityByItemId(itemId));
        int totalWriteOffs = normalizeCount(writeOffRepository.sumQuantityByItemId(itemId));
        return Math.max(0, totalReceipts - totalSales - totalWriteOffs);
    }

    public Integer getLastPurchasePrice(Long itemId) {
        return receiptRepository.findTopByItemIdOrderByReceivedOnDescCreatedAtDesc(itemId)
                .map(Receipt::getPurchasePrice)
                .orElse(null);
    }

    public Integer getLastMarkupPercentage(Long itemId) {
        return receiptRepository.findTopByItemIdOrderByReceivedOnDescCreatedAtDesc(itemId)
                .map(Receipt::getMarkupPercentage)
                .orElse(null);
    }

    public Integer getCurrentSalePrice(Long itemId) {
        return receiptRepository.findTopByItemIdOrderByReceivedOnDescCreatedAtDesc(itemId)
                .map(Receipt::getSalePrice)
                .orElse(null);
    }

    public int calculateStockValue(Long itemId) {
        Integer lastPurchasePrice = getLastPurchasePrice(itemId);
        if (lastPurchasePrice == null) {
            return 0;
        }
        return calculateCurrentStock(itemId) * lastPurchasePrice;
    }

    public StoreSubscription getSubscriptionSummary() {
        return storeSubscriptionRepository.findTopByOrderByIdAsc().orElseGet(this::buildDefaultSubscription);
    }

    public SubscriptionForm buildSubscriptionForm() {
        StoreSubscription subscription = getSubscriptionSummary();
        SubscriptionForm form = new SubscriptionForm();
        form.setStoreName(subscription.getStoreName());
        form.setTenantCode(subscription.getTenantCode());
        form.setPlanName(subscription.getPlanName());
        form.setStatus(subscription.getStatus());
        form.setMaxUsers(subscription.getMaxUsers());
        form.setBillingEmail(subscription.getBillingEmail());
        form.setBarcodeEnabled(subscription.isBarcodeEnabled());
        form.setStartedOn(subscription.getStartedOn());
        form.setExpiresOn(subscription.getExpiresOn());
        return form;
    }

    @Transactional
    public void updateSubscription(SubscriptionForm form) {
        if (form.getExpiresOn().isBefore(form.getStartedOn())) {
            throw new IllegalArgumentException("Дата окончания не может быть раньше даты начала");
        }

        StoreSubscription subscription = storeSubscriptionRepository.findTopByOrderByIdAsc().orElseGet(StoreSubscription::new);
        subscription.setStoreName(normalizeRequired(form.getStoreName()));
        subscription.setTenantCode(normalizeTenantCode(form.getTenantCode()));
        subscription.setPlanName(normalizeRequired(form.getPlanName()));
        subscription.setStatus(normalizeRequired(form.getStatus()).toUpperCase());
        subscription.setMaxUsers(form.getMaxUsers());
        subscription.setBillingEmail(normalizeOptional(form.getBillingEmail()));
        subscription.setBarcodeEnabled(form.isBarcodeEnabled());
        subscription.setStartedOn(form.getStartedOn());
        subscription.setExpiresOn(form.getExpiresOn());
        storeSubscriptionRepository.save(subscription);
    }

    public List<AppUser> getAllAdminUsers() {
        return appUserRepository.findAllByOrderByRoleAscUsernameAsc();
    }

    public long getClientCount() {
        return storeSubscriptionRepository.count();
    }

    public long getTotalUsersCount() {
        return appUserRepository.count();
    }

    public long getActiveUsersCount() {
        return appUserRepository.countByEnabledTrue();
    }

    public long getAvailableSeatsCount() {
        return Math.max(0, getSubscriptionSummary().getMaxUsers() - getActiveUsersCount());
    }

    public AdminUserForm buildAdminUserForm() {
        return new AdminUserForm();
    }

    public AdminUserForm getAdminUserForm(Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        AdminUserForm form = new AdminUserForm();
        form.setFullName(user.getFullName());
        form.setUsername(user.getUsername());
        form.setRole(user.getRole());
        form.setEnabled(user.isEnabled());
        return form;
    }

    @Transactional
    public void createAdminUser(AdminUserForm form) {
        validateUserPassword(form.getPassword(), true);
        String username = normalizeUsername(form.getUsername());
        if (appUserRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Пользователь с таким логином уже существует");
        }

        AppUser user = new AppUser();
        user.setFullName(normalizeRequired(form.getFullName()));
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword().trim()));
        user.setRole(form.getRole());
        user.setEnabled(form.isEnabled());
        appUserRepository.save(user);
    }

    @Transactional
    public void updateAdminUser(Long userId, AdminUserForm form, String currentUsername) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        String username = normalizeUsername(form.getUsername());
        if (appUserRepository.existsByUsernameAndIdNot(username, userId)) {
            throw new IllegalArgumentException("Пользователь с таким логином уже существует");
        }

        validateAdminSafety(user, form, currentUsername);
        validateUserPassword(form.getPassword(), false);

        user.setFullName(normalizeRequired(form.getFullName()));
        user.setUsername(username);
        user.setRole(form.getRole());
        user.setEnabled(form.isEnabled());
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(form.getPassword().trim()));
        }
        appUserRepository.save(user);
    }

    private ProductStockView buildProductStockView(Item item) {
        return new ProductStockView(
                item,
                calculateCurrentStock(item.getId()),
                getLastPurchasePrice(item.getId()),
                getLastMarkupPercentage(item.getId()),
                getCurrentSalePrice(item.getId()),
                calculateStockValue(item.getId())
        );
    }

    private void applyItemForm(Item item, ItemForm form, Long currentItemId) {
        item.setName(normalizeRequired(form.getName()));

        String barcode = normalizeOptional(form.getBarcode());
        if (barcode != null) {
            boolean exists = currentItemId == null
                    ? itemRepository.existsByBarcode(barcode)
                    : itemRepository.existsByBarcodeAndIdNot(barcode, currentItemId);
            if (exists) {
                throw new IllegalArgumentException("Товар с таким штрихкодом уже существует");
            }
        }
        item.setBarcode(barcode);

        if (form.getCategoryId() != null) {
            item.setCategory(getCategory(form.getCategoryId()));
        } else {
            item.setCategory(null);
        }

        item.setSupplier(normalizeOptional(form.getSupplier()));
        item.setUnit(normalizeOptional(form.getUnit()));
        item.setNotes(normalizeOptional(form.getNotes()));
    }

    private void validateAdminSafety(AppUser user, AdminUserForm form, String currentUsername) {
        if (user.getUsername().equalsIgnoreCase(currentUsername) && !form.isEnabled()) {
            throw new IllegalStateException("Нельзя отключить текущего пользователя");
        }

        boolean removesEnabledAdmin = user.isEnabled()
                && user.getRole() == UserRole.ADMIN
                && (!form.isEnabled() || form.getRole() != UserRole.ADMIN);
        if (removesEnabledAdmin && appUserRepository.countByRoleAndEnabledTrue(UserRole.ADMIN) <= 1) {
            throw new IllegalStateException("В системе должен остаться хотя бы один активный администратор");
        }
    }

    private void validateUserPassword(String password, boolean required) {
        if (password == null || password.isBlank()) {
            if (required) {
                throw new IllegalArgumentException("Пароль обязателен");
            }
            return;
        }

        if (password.trim().length() < 6) {
            throw new IllegalArgumentException("Пароль должен содержать минимум 6 символов");
        }
    }

    private StoreSubscription buildDefaultSubscription() {
        StoreSubscription subscription = new StoreSubscription();
        subscription.setStoreName("Мой магазин");
        subscription.setTenantCode("demo-store");
        subscription.setPlanName("START");
        subscription.setStatus("TRIAL");
        subscription.setMaxUsers(3);
        subscription.setBillingEmail("owner@example.com");
        subscription.setBarcodeEnabled(true);
        subscription.setStartedOn(LocalDate.now());
        subscription.setExpiresOn(LocalDate.now().plusDays(30));
        return subscription;
    }

    private int calculateSalePrice(int purchasePrice, int markupPercentage) {
        long total = (long) purchasePrice * (100L + markupPercentage);
        return (int) Math.round(total / 100.0);
    }

    private int normalizeCount(Integer value) {
        return value == null ? 0 : Math.max(0, value);
    }

    private int normalizeMoney(Integer value) {
        return value == null ? 0 : Math.max(0, value);
    }

    private int normalizePercent(Integer value) {
        return value == null ? 0 : Math.max(0, value);
    }

    private String normalizeRequired(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Обязательное поле не заполнено");
        }
        return value.trim();
    }

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeUsername(String value) {
        return normalizeRequired(value).toLowerCase();
    }

    private String normalizeTenantCode(String value) {
        return normalizeRequired(value).toLowerCase();
    }

    private static Collator buildRuTextCollator() {
        Collator collator = Collator.getInstance(new Locale("ru", "RU"));
        collator.setStrength(Collator.PRIMARY);
        return collator;
    }
}
