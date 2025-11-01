"use client";

import { useParams } from "next/navigation";
import { ProductForm } from "@/components/products/product-form";
import { useProductQuery } from "@/lib/api-hooks";
import { useTheme } from "next-themes";

export default function EditProductPage() {
  const params = useParams();
  const productId = parseInt(params.id as string);
  const { resolvedTheme } = useTheme();
  const isDark = resolvedTheme === "dark";

  const { data: product, isLoading, error } = useProductQuery(productId);

  if (isLoading) {
    return (
      <div
        className={`min-h-screen flex items-center justify-center ${
          isDark ? "bg-gray-900" : "bg-white"
        }`}
      >
        <div className={isDark ? "text-white" : "text-gray-900"}>
          Loading product...
        </div>
      </div>
    );
  }

  if (error || !product) {
    return (
      <div
        className={`min-h-screen flex items-center justify-center ${
          isDark ? "bg-gray-900" : "bg-white"
        }`}
      >
        <div className="text-red-500">
          Failed to load product. Please try again.
        </div>
      </div>
    );
  }

  return <ProductForm product={product} mode="edit" />;
}
