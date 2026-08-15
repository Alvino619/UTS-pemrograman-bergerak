package com.smartai.assistant.data.repository;

/**
 * Repository CRUD di atas [DatabaseHelper] (SQLite native, bukan Room).
 *
 * [DatabaseHelper] memakai API [android.database.sqlite.SQLiteDatabase] yang
 * sinkron/blocking — setiap pemanggilannya di sini dibungkus
 * `withContext(Dispatchers.IO)` supaya tidak pernah menahan main thread,
 * walau caller (mis. [com.smartai.assistant.ui.demo.ListActivity]) memanggilnya
 * dari `lifecycleScope` yang berjalan di Dispatchers.Main.
 *
 * @param databaseHelper Di-supply dari [com.smartai.assistant.di.AppContainer].
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0016\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0086@\u00a2\u0006\u0002\u0010\tJ\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000bH\u0086@\u00a2\u0006\u0002\u0010\rJ\u0018\u0010\u000e\u001a\u0004\u0018\u00010\f2\u0006\u0010\u0007\u001a\u00020\bH\u0086@\u00a2\u0006\u0002\u0010\tJ\u0016\u0010\u000f\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\fH\u0086@\u00a2\u0006\u0002\u0010\u0011J\u0016\u0010\u0012\u001a\u00020\u00062\u0006\u0010\u0010\u001a\u00020\fH\u0086@\u00a2\u0006\u0002\u0010\u0011R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0013"}, d2 = {"Lcom/smartai/assistant/data/repository/ItemRepository;", "", "databaseHelper", "Lcom/smartai/assistant/data/local/DatabaseHelper;", "(Lcom/smartai/assistant/data/local/DatabaseHelper;)V", "delete", "", "id", "", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAll", "", "Lcom/smartai/assistant/ui/demo/DemoItem;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getById", "insert", "item", "(Lcom/smartai/assistant/ui/demo/DemoItem;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "update", "app_debug"})
public final class ItemRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.local.DatabaseHelper databaseHelper = null;
    
    public ItemRepository(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.local.DatabaseHelper databaseHelper) {
        super();
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object insert(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.ui.demo.DemoItem item, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Long> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getAll(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.smartai.assistant.ui.demo.DemoItem>> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getById(long id, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.smartai.assistant.ui.demo.DemoItem> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object update(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.ui.demo.DemoItem item, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Integer> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object delete(long id, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Integer> $completion) {
        return null;
    }
}