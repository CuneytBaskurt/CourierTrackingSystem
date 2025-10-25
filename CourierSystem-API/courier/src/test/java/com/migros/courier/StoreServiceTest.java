package com.migros.courier;

import com.migros.courier.entity.Store;
import com.migros.courier.repository.StoreRepository;
import com.migros.courier.service.StoreService;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.CollectionUtils;

@Disabled("Tüm testler yeni mimariye geçiş için devre dışı bırakıldı.")
@ExtendWith({MockitoExtension.class})
class StoreServiceTest {
   /**
    @Mock
    private StoreRepository storeRepository;
    @InjectMocks
    private StoreService storeService;
    private List<Store> testStores;
    private Store testStore1;
    private Store testStore2;

    StoreServiceTest() {
    }

    @BeforeEach
    void setUp() {
        this.testStore1 = new Store();
        this.testStore1.setId(1);
        this.testStore1.setName("Migros Ataşehir");
        this.testStore1.setCity("İstanbul");
        this.testStore2 = new Store();
        this.testStore2.setId(2);
        this.testStore2.setName("Migros Kadıköy");
        this.testStore2.setCity("İstanbul");
        this.testStores = List.of(this.testStore1, this.testStore2);
    }

    @Test
    void whenAddStores_givenValidList_thenSaveAllStores() {
        Mockito.when(this.storeRepository.saveAll(Mockito.anyList())).thenReturn(this.testStores);
        this.storeService.addStores(this.testStores);
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(1))).saveAll(this.testStores);
    }

    @Test
    void whenAddStores_givenEmptyList_thenDoNothing() {
        this.storeService.addStores(Collections.emptyList());
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.never())).saveAll(Mockito.anyList());
    }

    @Test
    void whenAddStores_givenNullList_thenDoNothing() {
        this.storeService.addStores((List)null);
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.never())).saveAll(Mockito.anyList());
    }

    @Test
    void whenGetAllStores_givenStoresExist_thenReturnStoreList() {
        Mockito.when(this.storeRepository.findAll()).thenReturn(this.testStores);
        List<Store> result = this.storeService.getAllStores();
        Assertions.assertFalse(CollectionUtils.isEmpty(result));
        Assertions.assertEquals(2, result.size());
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(2))).findAll();
    }

    @Test
    void whenGetAllStores_givenNoStores_thenReturnEmptyList() {
        Mockito.when(this.storeRepository.findAll()).thenReturn(Collections.emptyList());
        List<Store> result = this.storeService.getAllStores();
        Assertions.assertTrue(result.isEmpty());
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(1))).findAll();
    }

    @Test
    void whenGetAllStoresByCity_givenStoresExistInCity_thenReturnStoreList() {
        String city = "İstanbul";
        Mockito.when(this.storeRepository.findByCity(city)).thenReturn(this.testStores);
        List<Store> result = this.storeService.getAllStoresByCity(city);
        Assertions.assertFalse(CollectionUtils.isEmpty(result));
        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("İstanbul", ((Store)result.get(0)).getCity());
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(2))).findByCity(city);
    }

    @Test
    void whenGetAllStoresByCity_givenNoStoresInCity_thenReturnEmptyList() {
        String city = "Ankara";
        Mockito.when(this.storeRepository.findByCity(city)).thenReturn(Collections.emptyList());
        List<Store> result = this.storeService.getAllStoresByCity(city);
        Assertions.assertTrue(result.isEmpty());
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(1))).findByCity(city);
    }

    @Test
    void whenFindNearestStores_givenStoresExist_thenReturnNearestStores() {
        double lat = 41.0;
        double lng = 29.0;
        int limit = 1;
        int distance = 1000;
        List<String> expectedStoreNames = List.of("Migros Ataşehir");
        Mockito.when(this.storeRepository.findNearestStoreNamesByDistance(lat, lng, (double)distance, limit)).thenReturn(expectedStoreNames);
        List<String> result = this.storeService.findNearestStores(lat, lng, limit, distance);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("Migros Ataşehir", result.get(0));
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(1))).findNearestStoreNamesByDistance(lat, lng, (double)distance, limit);
    }

    @Test
    void whenFindNearestStores_givenNoStores_thenReturnEmptyList() {
        double lat = 41.0;
        double lng = 29.0;
        int limit = 1;
        int distance = 1000;
        Mockito.when(this.storeRepository.findNearestStoreNamesByDistance(lat, lng, (double)distance, limit)).thenReturn(Collections.emptyList());
        List<String> result = this.storeService.findNearestStores(lat, lng, limit, distance);
        Assertions.assertTrue(result.isEmpty());
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(1))).findNearestStoreNamesByDistance(lat, lng, (double)distance, limit);
    }

    @Test
    void whenIsInRange_givenNearestStoreExists_thenReturnTrue() {
        double lat = 41.0;
        double lng = 29.0;
        double maxDistance = 100.0;
        List<String> nearestStores = List.of("Migros Ataşehir");
        Mockito.when(this.storeRepository.findNearestStoreNamesByDistance(lat, lng, maxDistance, 3)).thenReturn(nearestStores);
        boolean result = this.storeService.isInRange(lat, lng, maxDistance);
        Assertions.assertTrue(result);
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(1))).findNearestStoreNamesByDistance(lat, lng, maxDistance, 3);
    }

    @Test
    void whenIsInRange_givenNoNearestStore_thenReturnFalse() {
        double lat = 41.0;
        double lng = 29.0;
        double maxDistance = 100.0;
        Mockito.when(this.storeRepository.findNearestStoreNamesByDistance(lat, lng, maxDistance, 3)).thenReturn(Collections.emptyList());
        boolean result = this.storeService.isInRange(lat, lng, maxDistance);
        Assertions.assertFalse(result);
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(1))).findNearestStoreNamesByDistance(lat, lng, maxDistance, 3);
    }

    @Test
    void whenDeleteStore_givenStoreExists_thenDeleteAndReturnTrue() {
        int storeId = 1;
        Mockito.when(this.storeRepository.existsById(Integer.valueOf(storeId))).thenReturn(true);
        ((StoreRepository)Mockito.doNothing().when(this.storeRepository)).deleteById(Integer.valueOf(storeId));
        boolean result = this.storeService.deleteStore(storeId);
        Assertions.assertTrue(result);
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(1))).existsById(Integer.valueOf(storeId));
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(1))).deleteById(Integer.valueOf(storeId));
    }

    @Test
    void whenDeleteStore_givenStoreDoesNotExist_thenDoNothingAndReturnFalse() {
        int storeId = 999;
        Mockito.when(this.storeRepository.existsById(Integer.valueOf(storeId))).thenReturn(false);
        boolean result = this.storeService.deleteStore(storeId);
        Assertions.assertFalse(result);
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.times(1))).existsById(Integer.valueOf(storeId));
        ((StoreRepository)Mockito.verify(this.storeRepository, Mockito.never())).deleteById(Mockito.anyInt());
    }**/
}