package com.smartai.assistant.data.repository;

/**
 * Repository CRUD ke REST API (Retrofit) — pelengkap/pengganti [ItemRepository] (SQLite lokal)
 * untuk data [DemoItem].
 *
 * Setiap fungsi membungkus panggilan [ItemApiService] lewat [safeApiCall], yang menangani
 * response gagal ([Response.isSuccessful] == false) maupun exception jaringan
 * ([IOException] = tidak ada koneksi, [HttpException] = error HTTP lain) dan
 * mengonversinya menjadi [ApiResult] — caller (ViewModel) tidak perlu try-catch sendiri.
 *
 * @param apiService Di-supply dari [com.smartai.assistant.di.AppContainer]
 *  (default [com.smartai.assistant.data.remote.RetrofitInstance.api]).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u001c\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u00062\u0006\u0010\b\u001a\u00020\u0007H\u0086@\u00a2\u0006\u0002\u0010\tJ\u001c\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00062\u0006\u0010\f\u001a\u00020\rH\u0086@\u00a2\u0006\u0002\u0010\u000eJ\u001c\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00070\u00062\u0006\u0010\f\u001a\u00020\rH\u0086@\u00a2\u0006\u0002\u0010\u000eJ\u001a\u0010\u0010\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00070\u00110\u0006H\u0086@\u00a2\u0006\u0002\u0010\u0012J>\u0010\u0013\u001a\b\u0012\u0004\u0012\u0002H\u00140\u0006\"\u0004\b\u0000\u0010\u00142\"\u0010\u0015\u001a\u001e\b\u0001\u0012\u0010\u0012\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u0002H\u00140\u00180\u0017\u0012\u0006\u0012\u0004\u0018\u00010\u00010\u0016H\u0082@\u00a2\u0006\u0002\u0010\u0019J$\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00070\u00062\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\b\u001a\u00020\u0007H\u0086@\u00a2\u0006\u0002\u0010\u001bJ\f\u0010\u001c\u001a\u00020\u0007*\u00020\u001dH\u0002J\f\u0010\u001e\u001a\u00020\u001f*\u00020\u0007H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006 "}, d2 = {"Lcom/smartai/assistant/data/repository/ItemRemoteRepository;", "", "apiService", "Lcom/smartai/assistant/data/remote/ItemApiService;", "(Lcom/smartai/assistant/data/remote/ItemApiService;)V", "createItem", "Lcom/smartai/assistant/data/remote/ApiResult;", "Lcom/smartai/assistant/ui/demo/DemoItem;", "item", "(Lcom/smartai/assistant/ui/demo/DemoItem;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteItem", "", "id", "", "(ILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getItemById", "getItems", "", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "safeApiCall", "T", "block", "Lkotlin/Function1;", "Lkotlin/coroutines/Continuation;", "Lretrofit2/Response;", "(Lkotlin/jvm/functions/Function1;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "updateItem", "(ILcom/smartai/assistant/ui/demo/DemoItem;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "toDemoItem", "Lcom/smartai/assistant/data/remote/model/ItemResponse;", "toItemRequest", "Lcom/smartai/assistant/data/remote/model/ItemRequest;", "app_debug"})
public final class ItemRemoteRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.remote.ItemApiService apiService = null;
    
    public ItemRemoteRepository(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.remote.ItemApiService apiService) {
        super();
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getItems(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.smartai.assistant.data.remote.ApiResult<? extends java.util.List<com.smartai.assistant.ui.demo.DemoItem>>> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getItemById(int id, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.smartai.assistant.data.remote.ApiResult<com.smartai.assistant.ui.demo.DemoItem>> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object createItem(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.ui.demo.DemoItem item, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.smartai.assistant.data.remote.ApiResult<com.smartai.assistant.ui.demo.DemoItem>> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object updateItem(int id, @org.jetbrains.annotations.NotNull()
    com.smartai.assistant.ui.demo.DemoItem item, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.smartai.assistant.data.remote.ApiResult<com.smartai.assistant.ui.demo.DemoItem>> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object deleteItem(int id, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.smartai.assistant.data.remote.ApiResult<kotlin.Unit>> $completion) {
        return null;
    }
    
    /**
     * Menjalankan [block] di `Dispatchers.IO` dan menangkap tiga sumber kegagalan:
     * response HTTP gagal, tidak ada koneksi ([IOException]), atau error HTTP lain
     * ([HttpException]) — semuanya diubah menjadi [ApiResult.Error] yang aman
     * ditampilkan ke user, tidak pernah menyebabkan crash.
     */
    private final <T extends java.lang.Object>java.lang.Object safeApiCall(kotlin.jvm.functions.Function1<? super kotlin.coroutines.Continuation<? super retrofit2.Response<T>>, ? extends java.lang.Object> block, kotlin.coroutines.Continuation<? super com.smartai.assistant.data.remote.ApiResult<? extends T>> $completion) {
        return null;
    }
    
    private final com.smartai.assistant.ui.demo.DemoItem toDemoItem(com.smartai.assistant.data.remote.model.ItemResponse $this$toDemoItem) {
        return null;
    }
    
    private final com.smartai.assistant.data.remote.model.ItemRequest toItemRequest(com.smartai.assistant.ui.demo.DemoItem $this$toItemRequest) {
        return null;
    }
}