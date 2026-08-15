package com.smartai.assistant.data.remote;

/**
 * Endpoint REST API CRUD untuk item (materi Retrofit).
 *
 * Base URL dummy: JSONPlaceholder (lihat [RetrofitInstance]) — endpoint
 * `/posts` dipakai sebagai contoh, karena project ini belum punya backend
 * asli. GET pada JSONPlaceholder mengembalikan data statis; POST/PUT/DELETE
 * selalu membalas sukses tapi tidak benar-benar menyimpan perubahan di
 * server — cukup untuk mendemokan pemanggilan Retrofit end-to-end.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\b\u0004\bf\u0018\u00002\u00020\u0001J\u001e\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\b\u0001\u0010\u0005\u001a\u00020\u0006H\u00a7@\u00a2\u0006\u0002\u0010\u0007J\u001e\u0010\b\u001a\b\u0012\u0004\u0012\u00020\t0\u00032\b\b\u0001\u0010\n\u001a\u00020\u000bH\u00a7@\u00a2\u0006\u0002\u0010\fJ\u001e\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\b\u0001\u0010\n\u001a\u00020\u000bH\u00a7@\u00a2\u0006\u0002\u0010\fJ\u001a\u0010\u000e\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00040\u000f0\u0003H\u00a7@\u00a2\u0006\u0002\u0010\u0010J(\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\b\u0001\u0010\n\u001a\u00020\u000b2\b\b\u0001\u0010\u0005\u001a\u00020\u0006H\u00a7@\u00a2\u0006\u0002\u0010\u0012\u00a8\u0006\u0013"}, d2 = {"Lcom/smartai/assistant/data/remote/ItemApiService;", "", "createItem", "Lretrofit2/Response;", "Lcom/smartai/assistant/data/remote/model/ItemResponse;", "item", "Lcom/smartai/assistant/data/remote/model/ItemRequest;", "(Lcom/smartai/assistant/data/remote/model/ItemRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteItem", "", "id", "", "(ILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getItemById", "getItems", "", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "updateItem", "(ILcom/smartai/assistant/data/remote/model/ItemRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public abstract interface ItemApiService {
    
    @retrofit2.http.GET(value = "posts")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getItems(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super retrofit2.Response<java.util.List<com.smartai.assistant.data.remote.model.ItemResponse>>> $completion);
    
    @retrofit2.http.GET(value = "posts/{id}")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getItemById(@retrofit2.http.Path(value = "id")
    int id, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.smartai.assistant.data.remote.model.ItemResponse>> $completion);
    
    @retrofit2.http.POST(value = "posts")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object createItem(@retrofit2.http.Body()
    @org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.remote.model.ItemRequest item, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.smartai.assistant.data.remote.model.ItemResponse>> $completion);
    
    @retrofit2.http.PUT(value = "posts/{id}")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object updateItem(@retrofit2.http.Path(value = "id")
    int id, @retrofit2.http.Body()
    @org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.remote.model.ItemRequest item, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.smartai.assistant.data.remote.model.ItemResponse>> $completion);
    
    @retrofit2.http.DELETE(value = "posts/{id}")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object deleteItem(@retrofit2.http.Path(value = "id")
    int id, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super retrofit2.Response<kotlin.Unit>> $completion);
}