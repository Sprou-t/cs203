"use client";

import { useRouter } from "next/navigation";
import { ProductsTable } from "@/components/products/products-table";

export default function ProductsPage() {
  const router = useRouter();

  const handleAdd = () => {
    router.push("/products/new");
  };

  return (
    <div className="min-h-screen transition-all duration-300 bg-white dark:bg-gray-900">
      <div className="container mx-auto px-4 py-8 max-w-6xl">
        <ProductsTable onAdd={handleAdd} />
      </div>
    </div>
  );
}
