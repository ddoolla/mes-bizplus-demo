import createInventoryDetailModal from "../../domain/inventory/modal/detail.js";

document.addEventListener('DOMContentLoaded', function () {

    const searchForm = document.querySelector('#search-form');
    const detailButtons = document.querySelectorAll('.inventory-detail-button');
    const excelDownloadButton = document.querySelector('#excel-download-button');

    const inventoryDetailModal = createInventoryDetailModal();

    /* 엑셀 다운로드 */
    excelDownloadButton.addEventListener('click', async function () {
        const params = new URLSearchParams(new FormData(searchForm));

        window.location.href = `/api/inventories/excel/download?${params.toString()}`;
    });

    /* 상세보기 */
    detailButtons.forEach(button => {
        button.addEventListener('click', function (e) {
            const {itemId} = e.currentTarget.dataset;

            inventoryDetailModal.open({
                title: 'LOT별 재고 목록',
                url: `/inventories/modal/detail`,
                params: {itemId: itemId}
            });
        });
    })
});