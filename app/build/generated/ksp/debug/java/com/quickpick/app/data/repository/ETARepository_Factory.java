package com.quickpick.app.data.repository;

import com.quickpick.app.eta.ETAFetcher;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class ETARepository_Factory implements Factory<ETARepository> {
  private final Provider<ETAFetcher> etaFetcherProvider;

  public ETARepository_Factory(Provider<ETAFetcher> etaFetcherProvider) {
    this.etaFetcherProvider = etaFetcherProvider;
  }

  @Override
  public ETARepository get() {
    return newInstance(etaFetcherProvider.get());
  }

  public static ETARepository_Factory create(Provider<ETAFetcher> etaFetcherProvider) {
    return new ETARepository_Factory(etaFetcherProvider);
  }

  public static ETARepository newInstance(ETAFetcher etaFetcher) {
    return new ETARepository(etaFetcher);
  }
}
