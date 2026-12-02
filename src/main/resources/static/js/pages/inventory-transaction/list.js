import datepicker from "../../common/datepicker.js";

document.addEventListener('DOMContentLoaded', function () {

    const searchForm = document.querySelector('#search-form');
    const excelDownloadButton = document.querySelector('#excel-download-button');

    datepicker.initRange({
        formId: 'search-form',
        from: 'startDate',
        to: 'endDate',
    });

    /* 엑셀 다운로드 */
    excelDownloadButton.addEventListener('click', async function () {
        const params = new URLSearchParams(new FormData(searchForm));

        window.location.href = `/api/inventory-transactions/excel/download?${params.toString()}`;
    });
});