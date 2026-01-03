<template>
  <footer class="bg-gray-100 dark:bg-gray-800 mt-auto">
    <div class="max-w-6xl mx-auto px-4 py-8">
      <div class="flex flex-col md:flex-row justify-between items-center gap-4">
        <p class="text-gray-600 dark:text-gray-400 text-sm">
          &copy; {{ new Date().getFullYear() }} My Blog. All rights reserved.
        </p>
        <div class="flex items-center gap-4">
          <a href="#" class="text-gray-600 dark:text-gray-400 hover:text-primary-600">
            <ClientOnly>
              <Icon name="mdi:github" class="w-5 h-5" />
            </ClientOnly>
          </a>
          <a href="#" class="text-gray-600 dark:text-gray-400 hover:text-primary-600">
            <ClientOnly>
              <Icon name="mdi:twitter" class="w-5 h-5" />
            </ClientOnly>
          </a>
          <a href="#" class="text-gray-600 dark:text-gray-400 hover:text-primary-600">
            <ClientOnly>
              <Icon name="mdi:email" class="w-5 h-5" />
            </ClientOnly>
          </a>
        </div>
      </div>
    </div>
  </footer>
</template>
