package ir.truelearn.digikala.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.truelearn.digikala.util.Constants.API_KEY
import ir.truelearn.digikala.util.Constants.BASE_URL
import ir.truelearn.digikala.util.Constants.PURCHASE_URL
import ir.truelearn.digikala.util.Constants.TIMEOUT_IN_SECOND
import ir.truelearn.digikala.core.session.SessionStore
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttp(session: SessionStore): OkHttpClient = createOkHttp { session.state.value.language }

    internal fun createOkHttp(language: () -> String): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_IN_SECOND, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_IN_SECOND, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_IN_SECOND, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()

            if (chain.request().url.toString().startsWith(BASE_URL)) {
                request
                    .addHeader("x-api-key", API_KEY)
                    .addHeader("lang", language())
            }
            chain.proceed(request.build())
        }
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()


    @Provides
    @Singleton
    @Named("purchaseUrl")
    fun providePurchaseRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(PURCHASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()


}