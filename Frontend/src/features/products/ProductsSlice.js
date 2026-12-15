import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import { fetchProducts } from '../../api/api';

const initialState = {
  products: [],
  loading: false,
  error: "",
  filteredProducts: [],
  product: "",
  sortingOption: "",
  page: 0,
  size: 10,
  totalElements: 0,
  totalPages: 0,
};

export const getProducts = createAsyncThunk(
  "products/getProducts",
  async (params = {}) => {
    const response = await fetchProducts(params);
    // Handle both old and new API response format
    if (response.data.success && response.data.data) {
      return response.data.data; // New paginated format
    }
    return response.data; // Old format (array)
  }
);

export const productsSlice = createSlice({
  name: "products",
  initialState,
  reducers: {
    filterProducts: (state, action) => {
      state.filteredProducts =
        action.payload === "all"
          ? state.products
          : state.products.filter((item) => item.flavor === action.payload);
    },

    setSortingOption: (state, action) => {
      state.sortingOption = action.payload;
    },

    sortProducts: (state) => {
      const productsToSort = state.filteredProducts.length !== 0 ? state.filteredProducts : state.products;
      state.filteredProducts = [...productsToSort].sort((a, b) => {
        switch (state.sortingOption) {
          case "Price (Low to High)":
            return a.price - b.price;
          case "Price (High to Low)":
            return b.price - a.price;
          case "Top Rated":
          default:
            return (b.rating || 0) - (a.rating || 0);
        }
      });
    },

    displayProduct: (state, action) => {
      state.product = action.payload;
    },

    setPagination: (state, action) => {
      state.page = action.payload.page ?? state.page;
      state.size = action.payload.size ?? state.size;
      state.totalElements = action.payload.totalElements ?? state.totalElements;
      state.totalPages = action.payload.totalPages ?? state.totalPages;
    },
  },

  extraReducers: (builder) => {
    builder.addCase(getProducts.pending, (state) => {
      state.loading = true;
    });
    builder.addCase(getProducts.fulfilled, (state, action) => {
      state.loading = false;

      // Handle paginated response
      if (action.payload && action.payload.content) {
        state.products = action.payload.content;
        state.totalElements = action.payload.totalElements;
        state.totalPages = action.payload.totalPages;
        state.page = action.payload.pageNumber;
        state.size = action.payload.pageSize;
      } else {
        state.products = action.payload;
      }
      state.error = "";
    });
    builder.addCase(getProducts.rejected, (state, action) => {
      state.loading = false;
      state.products = [];
      state.error = action.error.message;
    });
  },
});

export const {
  filterProducts,
  displayProduct,
  sortProducts,
  setSortingOption,
  setPagination,
} = productsSlice.actions;
export default productsSlice.reducer;
