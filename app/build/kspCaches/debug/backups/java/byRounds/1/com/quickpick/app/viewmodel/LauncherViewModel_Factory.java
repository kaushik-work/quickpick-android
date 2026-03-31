package com.quickpick.app.viewmodel;

import com.quickpick.app.data.repository.ETARepository;
import com.quickpick.app.data.repository.LocationRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class LauncherViewModel_Factory implements Factory<LauncherViewModel> {
  private final Provider<LocationRepository> locationRepositoryProvider;

  private final Provider<ETARepository> etaRepositoryProvider;

  public LauncherViewModel_Factory(Provider<LocationRepository> locationRepositoryProvider,
      Provider<ETARepository> etaRepositoryProvider) {
    this.locationRepositoryProvider = locationRepositoryProvider;
    this.etaRepositoryProvider = etaRepositoryProvider;
  }

  @Override
  public LauncherViewModel get() {
    return newInstance(locationRepositoryProvider.get(), etaRepositoryProvider.get());
  }

  public static LauncherViewModel_Factory create(
      Provider<LocationRepository> locationRepositoryProvider,
      Provider<ETARepository> etaRepositoryProvider) {
    return new LauncherViewModel_Factory(locationRepositoryProvider, etaRepositoryProvider);
  }

  public static LauncherViewModel newInstance(LocationRepository locationRepository,
      ETARepository etaRepository) {
    return new LauncherViewModel(locationRepository, etaRepository);
  }
}
