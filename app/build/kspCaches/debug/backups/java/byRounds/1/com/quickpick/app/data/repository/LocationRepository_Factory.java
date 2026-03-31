package com.quickpick.app.data.repository;

import com.quickpick.app.location.LocationHelper;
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
public final class LocationRepository_Factory implements Factory<LocationRepository> {
  private final Provider<LocationHelper> locationHelperProvider;

  public LocationRepository_Factory(Provider<LocationHelper> locationHelperProvider) {
    this.locationHelperProvider = locationHelperProvider;
  }

  @Override
  public LocationRepository get() {
    return newInstance(locationHelperProvider.get());
  }

  public static LocationRepository_Factory create(Provider<LocationHelper> locationHelperProvider) {
    return new LocationRepository_Factory(locationHelperProvider);
  }

  public static LocationRepository newInstance(LocationHelper locationHelper) {
    return new LocationRepository(locationHelper);
  }
}
